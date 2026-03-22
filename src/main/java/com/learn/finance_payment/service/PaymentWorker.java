package com.learn.finance_payment.service;

import java.util.concurrent.Executor;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.command.PaymentCommand;
import com.learn.finance_payment.enums.PaymentStatus;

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
                PaymentCommand command = queue.take();
                executeWithRetry(command);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.info("Worker interrupted, shutting down");
            } catch (Exception e) {
                log.error("Worker error message: {}", e.getMessage(), e);
            }
        }
	}
	
	private void executeWithRetry(PaymentCommand command) {
		int maxRetry = 3;
        int attempt = 0;
        
        while (attempt < maxRetry) {
            try {

                log.info("Executing command, attempt: {}", attempt + 1);

                PaymentStatus status = command.execute();

                if (status == PaymentStatus.SUCCESS) {
                    log.info("Payment success");
                    return;
                }

            } catch (Exception e) {
                log.error("Error: {}", e.getMessage(), e);
            }

            attempt++;

            try {
                Thread.sleep(1000L * attempt); // exponential backoff
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        log.warn("Payment failed after {} retries", maxRetry);
    }
}
