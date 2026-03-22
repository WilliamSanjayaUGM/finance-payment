package com.learn.finance_payment.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PaymentMethod {
	POINT,
	VIRTUAL_ACCOUNT,
	TRANSFER,
	CREDIT_CARD;
	
	@JsonCreator
    public static PaymentMethod from(String value) {
        return PaymentMethod.valueOf(value.toUpperCase());
    }
}
