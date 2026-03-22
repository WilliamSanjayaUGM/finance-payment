package com.learn.finance_payment.context;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.memento.PaymentMemento;
import com.learn.finance_payment.strategy.PaymentStrategy;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
public class PaymentContext {
	@Setter
	private PaymentState state;
	
	@Setter
	@Getter
	private PaymentStatus finalStatus;
	
	@Getter
	@Setter
	private PaymentStrategy strategy;
	
	@Getter
	private final UUID userId;
	
	@Getter
	private final BigDecimal amount;
	
	@Getter
	private final PaymentHandler handler;
	
	@Getter
	private final PaymentMethod requestMethod;
	
	@Getter
	private final UUID merchantCode;
	
	@Getter
	private final String idempotencyKey;
	
	// create snapshot
	public PaymentMemento save() {
		return new PaymentMemento(state, finalStatus);
	}
	
	// restore snapshot
	public void restore(PaymentMemento memento) {
		this.state = memento.getState();
		this.finalStatus = memento.getStatus();
	}
	
	public void process() {
		state.handle(this);
	}
}
