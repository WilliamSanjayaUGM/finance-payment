package com.learn.finance_payment.context;

public interface PaymentState {
	void handle(PaymentContext context);
}
