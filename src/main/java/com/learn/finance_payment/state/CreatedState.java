package com.learn.finance_payment.state;

import com.learn.finance_payment.context.PaymentContext;
import com.learn.finance_payment.context.PaymentState;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CreatedState implements PaymentState{

	@Override
	public void handle(PaymentContext context) {
		log.info("Payment created userId: {}", context.getUserId());
		
		context.setState(new ProcessingState());
		context.process();
	}

}
