package com.brightideas.service;

import com.brightideas.config.AppProperties;
import com.brightideas.dto.CreditPackResponse;
import com.brightideas.dto.CreditSummaryResponse;
import com.brightideas.dto.PaymentResponse;
import com.brightideas.dto.SparkResponse;
import com.brightideas.dto.TransactionResponse;
import com.brightideas.entity.CreditTransaction;
import com.brightideas.entity.Idea;
import com.brightideas.entity.Payment;
import com.brightideas.entity.PaymentStatus;
import com.brightideas.entity.TransactionType;
import com.brightideas.entity.User;
import com.brightideas.exception.BadRequestException;
import com.brightideas.exception.InsufficientCreditsException;
import com.brightideas.exception.NotFoundException;
import com.brightideas.payment.CheckoutRequest;
import com.brightideas.payment.CheckoutSession;
import com.brightideas.payment.PaymentGateway;
import com.brightideas.repository.CreditTransactionRepository;
import com.brightideas.repository.PaymentRepository;
import com.brightideas.repository.UserRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * Credits: balance, purchases through the external payment service, and sparks (gifts to idea authors).
 *
 * Note: balance changes use atomic MongoDB updates (a debit can never make a balance negative), but
 * the steps of one operation are not wrapped in a transaction, which would need a MongoDB replica set.
 */
@Service
public class CreditService {

    private static final int RECENT_TRANSACTIONS = 20;

    private final UserRepository userRepository;
    private final IdeaService ideaService;
    private final PaymentRepository paymentRepository;
    private final CreditTransactionRepository transactionRepository;
    private final PaymentGateway paymentGateway;
    private final BadgeService badgeService;
    private final AppProperties properties;

    public CreditService(
            UserRepository userRepository,
            IdeaService ideaService,
            PaymentRepository paymentRepository,
            CreditTransactionRepository transactionRepository,
            PaymentGateway paymentGateway,
            BadgeService badgeService,
            AppProperties properties) {
        this.userRepository = userRepository;
        this.ideaService = ideaService;
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
        this.paymentGateway = paymentGateway;
        this.badgeService = badgeService;
        this.properties = properties;
    }

    public CreditSummaryResponse summary(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found."));
        List<TransactionResponse> recent = transactionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, RECENT_TRANSACTIONS)).stream()
                .map(tx -> new TransactionResponse(tx.getId(), tx.getType(), tx.getAmount(), tx.getIdeaId(), tx.getCreatedAt()))
                .toList();
        return new CreditSummaryResponse(user.getCredits(), recent);
    }

    public List<CreditPackResponse> packs() {
        String currency = properties.payment().currency();
        return Arrays.stream(CreditPack.values())
                .map(pack -> new CreditPackResponse(pack.id(), pack.credits(), pack.priceCents(), currency))
                .toList();
    }

    public List<PaymentResponse> payments(String userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(CreditService::toResponse).toList();
    }

    /** Starts a purchase. Credits are added only once the payment is confirmed as paid. */
    public PaymentResponse purchase(String userId, String packId) {
        CreditPack pack = CreditPack.fromId(packId);

        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setPackId(pack.id());
        payment.setCredits(pack.credits());
        payment.setAmountCents(pack.priceCents());
        payment.setCurrency(properties.payment().currency());
        payment = paymentRepository.save(payment);

        CheckoutSession session = paymentGateway.createCheckout(new CheckoutRequest(
                payment.getId(), userId, pack.priceCents(), payment.getCurrency(), pack.credits() + " Bright Ideas credits"));
        payment.setProviderReference(session.providerReference());
        payment.setCheckoutUrl(session.checkoutUrl());
        payment = paymentRepository.save(payment);

        if (session.initialStatus() != PaymentStatus.PENDING) {
            applyPaymentResult(session.providerReference(), session.initialStatus());
            payment = paymentRepository.findById(payment.getId()).orElse(payment);
        }
        return toResponse(payment);
    }

    /**
     * Records the outcome of a payment (called by the webhook, or right away by a synchronous gateway).
     * Safe to call several times: a payment is settled once, so credits are never granted twice.
     */
    public void applyPaymentResult(String providerReference, PaymentStatus status) {
        if (status == PaymentStatus.PENDING) {
            throw new BadRequestException("A payment result must be 'paid' or 'failed'.");
        }
        Payment settled = paymentRepository.transitionFromPending(providerReference, status).orElse(null);
        if (settled == null) {
            if (paymentRepository.findByProviderReference(providerReference).isEmpty()) {
                throw new NotFoundException("Unknown payment reference.");
            }
            return; // already settled: webhook retry
        }
        if (status == PaymentStatus.PAID) {
            userRepository.addCredits(settled.getUserId(), settled.getCredits());
            transactionRepository.save(new CreditTransaction(
                    settled.getUserId(), TransactionType.PURCHASE, settled.getCredits(), null, settled.getId()));
        }
    }

    /** Gives credits from the sender to the author of an idea. */
    public SparkResponse sendSpark(String senderId, String ideaId, long amount) {
        Idea idea = ideaService.findOrThrow(ideaId);
        if (idea.getAuthorId().equals(senderId)) {
            throw new BadRequestException("You cannot give a spark to your own idea.");
        }
        if (!userRepository.tryDebitCredits(senderId, amount)) {
            throw new InsufficientCreditsException();
        }
        try {
            userRepository.addCredits(idea.getAuthorId(), amount);
        } catch (RuntimeException e) {
            userRepository.addCredits(senderId, amount); // give the credits back
            throw e;
        }
        transactionRepository.save(new CreditTransaction(senderId, TransactionType.SPARK_SENT, -amount, ideaId, null));
        transactionRepository.save(
                new CreditTransaction(idea.getAuthorId(), TransactionType.SPARK_RECEIVED, amount, ideaId, null));
        badgeService.evaluate(senderId);

        long balance = userRepository.findById(senderId).map(User::getCredits).orElse(0L);
        return new SparkResponse(ideaId, amount, balance);
    }

    private static PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(), payment.getStatus(), payment.getCredits(), payment.getAmountCents(),
                payment.getCurrency(), payment.getCheckoutUrl(), payment.getCreatedAt());
    }
}
