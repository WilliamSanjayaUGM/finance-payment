package com.learn.finance_payment.decorator;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.strategy.PaymentStrategy;
import com.learn.finance_payment.visitor.PaymentVisitor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

//decorator used to log payment execution. Besides manual log, perhaps if you want can also persist the "execution" to DB
@RequiredArgsConstructor
@Slf4j
public class LoggingPaymentDecorator implements PaymentStrategy{
	private final PaymentStrategy delegate;

	@Override
	public PaymentMethod getMethod() {
		return delegate.getMethod();
	}

	@Override
	public PaymentResult proccess(UUID userId, BigDecimal amount, UUID merchantCode,String idempotencyKey) {
		long start = System.currentTimeMillis();
		log.info("Start payment for method {} | for userId {} | amount {}", getMethod().name(), userId, amount);
		
		PaymentResult result = delegate.proccess(userId, amount, merchantCode, idempotencyKey);
		
		long duration = System.currentTimeMillis() - start;
		log.info("End payment for for userId {} | status {} | duration {} ms", userId, result.getStatus().name(), duration);
		
		return result;
	}

	@Override
	public void accept(PaymentVisitor visitor) {
		delegate.accept(visitor);
	}

	@Override
	public PaymentHandler createHandler() {
		return delegate.createHandler();
	}
}
