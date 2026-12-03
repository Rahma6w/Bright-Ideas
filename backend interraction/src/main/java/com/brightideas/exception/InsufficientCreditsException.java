package com.brightideas.exception;

import org.springframework.http.HttpStatus;

public class InsufficientCreditsException extends ApiException {

    public InsufficientCreditsException() {
        super(HttpStatus.PAYMENT_REQUIRED, "Not enough credits.");
    }
}
