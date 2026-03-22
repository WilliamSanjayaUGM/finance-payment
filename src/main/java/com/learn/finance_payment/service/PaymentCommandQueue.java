package com.learn.finance_payment.service;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.command.PaymentCommand;

@Component
public class PaymentCommandQueue {
	private final BlockingQueue<PaymentCommand> queue = new ArrayBlockingQueue<>(100);
	
	public boolean submit(PaymentCommand command) {
		return queue.offer(command);
	}
	
	public PaymentCommand take() throws InterruptedException {
		return queue.take();
	}
}
