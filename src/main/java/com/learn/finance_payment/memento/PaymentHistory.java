package com.learn.finance_payment.memento;

import java.util.Stack;

import com.learn.finance_payment.context.PaymentContext;

public class PaymentHistory {
	private final Stack<PaymentMemento> history = new Stack<>();
	
	public void save(PaymentContext context) {
		history.push(context.save());
	}
	
	public PaymentMemento undo() {
		return history.pop();
	}
}
