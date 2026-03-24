package com.learn.finance_payment.handler;

import java.util.List;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.strategy.PaymentStrategy;

@Component
public class PaymentChainBuilder {
//	private final PaymentHandlerFactory handlerFactory;
		
	public PaymentHandler build(List<PaymentStrategy> paymentStrategyList) {
		PaymentHandler head = null;
		PaymentHandler current = null;
		
		for(PaymentStrategy strategy : paymentStrategyList) {
			PaymentHandler handler = strategy.createHandler();
			
			if (head == null) {
                head = handler;
                current = handler;
            } else {
                current = current.setNext(handler);
            }
		}
		return head;
	}
}
