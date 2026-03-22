package com.learn.finance_payment.state;

import com.learn.finance_payment.context.PaymentContext;
import com.learn.finance_payment.context.PaymentState;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FailedState implements PaymentState{

	@Override
	public void handle(PaymentContext context) {
		log.info("Payment Failed userId: {}", context.getUserId());
	}

}
