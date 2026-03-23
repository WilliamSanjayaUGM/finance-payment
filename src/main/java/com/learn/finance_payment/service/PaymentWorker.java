package com.learn.finance_payment.service;

import java.util.concurrent.Executor;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.command.PaymentCommand;
import com.learn.finance_payment.decorator.PaymentRetryDecorator;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentWorker {
	
	private final PaymentCommandQueue queue;
	private final Executor executor;
	
	@PostConstruct
	public void start() {
		int workerCount = 5;
        for (int i = 0; i < workerCount; i++) {
            executor.execute(this::runWorker);
        }

        log.info("PaymentWorker started with {} workers", workerCount);
	}
	
	private void runWorker() {
		while (!Thread.currentThread().isInterrupted()) {
            try {
                PaymentCommand command = new PaymentRetryDecorator(queue.take());
                command.execute();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.info("Worker interrupted, shutting down");
            } catch (Exception e) {
                log.error("Worker error message: {}", e.getMessage(), e);
            }
        }
	}
}
