package com.learn.finance_payment.handler;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.strategy.PaymentStrategy;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SplitPaymentHandler extends PaymentHandler{
	private final PaymentStrategy strategy;
	
	@Override
	protected PaymentStrategy getStrategy() {
		return strategy;
	}

	@Override
	protected PaymentResult tryProcess(UUID userId, BigDecimal amount, UUID merchantCode, PaymentMethod requestMethod,
			String idempotencyKey) {
		return strategy.proccess(userId, amount, merchantCode, idempotencyKey);
	}

}
