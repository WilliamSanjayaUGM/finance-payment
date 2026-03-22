package com.learn.finance_payment.state;

import com.learn.finance_payment.context.PaymentContext;
import com.learn.finance_payment.context.PaymentState;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.model.PaymentResult;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProcessingState implements PaymentState{

	@Override
	public void handle(PaymentContext context) {
		log.info("Processing Payment userId: {}", context.getUserId());
//		PaymentResult status = context.getStrategy().proccess(context.getUserId(), context.getAmount());
		
		PaymentResult result = context.getHandler().handle(context);
		if (result.getStatus() == PaymentStatus.SUCCESS) {
            context.setState(new SuccessState());
        } else {
            context.setState(new FailedState());
        }
		
		context.process();
	}

}
