package com.brightideas.entity;

import com.fasterxml.jackson.annotation.JsonValue;

/** Why a credit balance changed. JSON form: "welcome-bonus", "purchase", "spark-sent", "spark-received". */
public enum TransactionType {
    WELCOME_BONUS("welcome-bonus"),
    PURCHASE("purchase"),
    SPARK_SENT("spark-sent"),
    SPARK_RECEIVED("spark-received");

    private final String value;

    TransactionType(String value) {
        this.value = value;
    }

    @JsonValue
    public String value() {
        return value;
    }
}
