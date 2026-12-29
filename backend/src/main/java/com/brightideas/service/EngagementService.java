package com.brightideas.service;

/* Bright Ideas — Service métier (EngagementService) implémentant les règles applicatives et validations. */
import com.brightideas.credits.CreditTransaction;
import com.brightideas.credits.CreditTransactionRepository;
import com.brightideas.credits.TransactionType;
import com.brightideas.dto.PersonRow;
import com.brightideas.dto.Times;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.Reaction;
import com.brightideas.repository.ReactionRepository;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Who reacted to an idea and who sent it gifts (the lists behind the counters). */
@Service
/** Définition de class EngagementService. */
public class EngagementService {
    private final ReactionRepository reactions; private final CreditTransactionRepository transactions;
    private final PostService postService; private final UserService userService;

    public EngagementService(ReactionRepository reactions, CreditTransactionRepository transactions, PostService postService, UserService userService) {
        this.reactions = reactions; this.transactions = transactions; this.postService = postService; this.userService = userService;
    }

    /** Méthode reactors : exécute cette opération métier. */
    public List<PersonRow> reactors(String postId, String viewerId) {
        postService.visiblePost(postId, viewerId); // same visibility rules as the idea itself
        List<Reaction> list = reactions.findByPostIdIn(List.of(postId));
        Map<String, UserSummary> people = userService.summaries(list.stream().map(Reaction::getUserId).toList());
        return list.stream().filter(r -> people.containsKey(r.getUserId()))
            .sorted(Comparator.comparing(Reaction::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .map(r -> new PersonRow(people.get(r.getUserId()), r.getType().name(), null, Times.instant(r.getCreatedAt()))).toList();
    }

    /** Méthode giftGivers : exécute cette opération métier. */
    public List<PersonRow> giftGivers(String postId, String viewerId) {
        postService.visiblePost(postId, viewerId);
        List<CreditTransaction> list = transactions.findByPostId(postId).stream().filter(t -> t.getType() == TransactionType.GIFT_POST).toList();
        Map<String, UserSummary> people = userService.summaries(list.stream().map(CreditTransaction::getUserId).toList());
        return list.stream().filter(t -> people.containsKey(t.getUserId()))
            .sorted(Comparator.comparing(CreditTransaction::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .map(t -> new PersonRow(people.get(t.getUserId()), t.getGift().name(), t.getNote(), Times.instant(t.getCreatedAt()))).toList();
    }
}
