package com.learn.finance_payment.state;

import com.learn.finance_payment.context.PaymentContext;
import com.learn.finance_payment.context.PaymentState;
import com.learn.finance_payment.enums.PaymentStatus;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SuccessState implements PaymentState{

	@Override
	public void handle(PaymentContext context) {
		log.info("Payment Success userId: {}", context.getUserId());
		
		context.setFinalStatus(PaymentStatus.SUCCESS);
	}

}
