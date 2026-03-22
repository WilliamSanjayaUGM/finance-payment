package com.learn.finance_payment.model;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TransactionRequestDto {
	private UUID userId;
	private BigDecimal amount;
	private UUID merchantCode;
	private PaymentMethod paymentMethod;
}
