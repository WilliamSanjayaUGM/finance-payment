package com.learn.finance_payment.handler;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.context.PaymentContext;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.strategy.PaymentStrategy;

public abstract class PaymentHandler {
	protected PaymentHandler next;
	
	public PaymentHandler setNext(PaymentHandler next) {
		this.next = next;
		return next;
	}
	
	public PaymentResult handle(PaymentContext context) {
		PaymentResult result = tryProcess(context.getUserId(), context.getAmount(), context.getMerchantCode() 
				,context.getRequestMethod(), context.getIdempotencyKey());
		
		if(PaymentStatus.SUCCESS == result.getStatus()) {
			context.setStrategy(getStrategy());
			return result;
		}
		
		if(next!=null) {
			return next.handle(context);
		}
		
		return PaymentResult.builder()
				.deductedAmount(null)
				.status(PaymentStatus.FAILED)
				.build();
	}
	
	protected abstract PaymentStrategy getStrategy();
	
	protected abstract PaymentResult tryProcess(
			UUID userId, BigDecimal amount, UUID merchantCode ,PaymentMethod requestMethod, String idempotencyKey);
}
