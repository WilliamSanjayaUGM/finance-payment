package com.learn.finance_payment.service.composite;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.strategy.PaymentStrategy;
import com.learn.finance_payment.visitor.PaymentVisitor;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FallbackPaymentStrategy implements PaymentStrategy{
	private final List<PaymentStrategy> strategies;
	
	@Override
	public PaymentMethod getMethod() {
		return null;
	}

	@Override
	public PaymentResult proccess(UUID userId, BigDecimal amount, UUID merchantCode, String idempotencyKey) {
		for(PaymentStrategy strategy : strategies) {
			PaymentResult result = strategy.proccess(userId, amount, merchantCode, idempotencyKey);

            if (result.getStatus() == PaymentStatus.SUCCESS) {
                return result;
            }
		}
		return PaymentResult.builder()
				.deductedAmount(null)
				.status(PaymentStatus.FAILED)
				.build();
	}

	@Override
	public void accept(PaymentVisitor visitor) {
		for(PaymentStrategy strategy : strategies) {
			strategy.accept(visitor);
		}
	}
	
	//Note: Now below is currently not used yet
	@Override
	public PaymentHandler createHandler() {
		return null;
	}

}
