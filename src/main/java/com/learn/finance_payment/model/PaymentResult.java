package com.learn.finance_payment.model;

import java.math.BigDecimal;

import com.learn.finance_payment.enums.PaymentStatus;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PaymentResult {
	private PaymentStatus status;
	private BigDecimal deductedAmount;
	private String walletReferenceId;
}
