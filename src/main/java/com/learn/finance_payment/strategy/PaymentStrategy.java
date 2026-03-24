package com.learn.finance_payment.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.visitor.PaymentVisitor;

public interface PaymentStrategy {
	PaymentMethod getMethod();
	
	PaymentResult proccess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey);
	
	PaymentHandler createHandler();
	
	//visitor pattern below
	void accept(PaymentVisitor visitor);
}
