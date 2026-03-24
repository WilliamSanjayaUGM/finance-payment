package com.learn.finance_payment.service.composite;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.SplitPaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.strategy.PaymentStrategy;
import com.learn.finance_payment.visitor.PaymentVisitor;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SplitPaymentStrategy implements PaymentStrategy{
	private final List<PaymentStrategy> strategies;
	
	@Override
	public PaymentMethod getMethod() {
		return null;
	}

	@Override
	public PaymentResult proccess(UUID userId, BigDecimal amount, UUID merchantCode, String idempotencyKey) {
		BigDecimal remaining = amount;
		for(PaymentStrategy strategy : strategies) {
			
			if(remaining.compareTo(BigDecimal.ZERO) <=0) {
				break;
			}
			
			PaymentResult result = strategy.proccess(userId, remaining, merchantCode, idempotencyKey);
			
			if(result.getDeductedAmount().compareTo(BigDecimal.ZERO) > 0) {
				remaining = remaining.subtract(result.getDeductedAmount());
			}
		}
		
		if(remaining.compareTo(BigDecimal.ZERO) == 0) {
			return PaymentResult.builder()
					.deductedAmount(amount)
					.status(PaymentStatus.SUCCESS)
					.build();
		}
		
		return PaymentResult.builder()
				.deductedAmount(amount.subtract(remaining))
				.status(PaymentStatus.FAILED)
				.build();
	}
	
	@Override
	public void accept(PaymentVisitor visitor) {
		for(PaymentStrategy strategy : strategies) {
			strategy.accept(visitor);
		}
	}

	@Override
	public PaymentHandler createHandler() {
		return new SplitPaymentHandler(this);
	}
}
