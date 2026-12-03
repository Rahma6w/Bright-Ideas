package com.brightideas.payment;

import com.brightideas.config.AppProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfig {

    /**
     * Active while app.payment.provider is "mock" (the default). To use a real provider, create a bean that
     * implements PaymentGateway and set app.payment.provider to another value (e.g. "stripe").
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.payment", name = "provider", havingValue = "mock", matchIfMissing = true)
    PaymentGateway mockPaymentGateway(AppProperties properties) {
        return new MockPaymentGateway(properties.payment().mockAutoConfirm());
    }
}
