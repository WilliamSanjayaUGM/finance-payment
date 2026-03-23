package com.learn.finance_payment.decorator;

import com.learn.finance_payment.command.PaymentCommand;
import com.learn.finance_payment.enums.PaymentStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class PaymentRetryDecorator implements PaymentCommand{
	private final PaymentCommand command;

    private static final int MAX_RETRY = 3;

    @Override
    public PaymentStatus execute() {
        return executeWithRetry();
    }

    private PaymentStatus executeWithRetry() {

        int attempt = 0;

        while (attempt < MAX_RETRY && !Thread.currentThread().isInterrupted()) {

            try {

                log.info("Executing payment command, attempt {}", attempt + 1);

                PaymentStatus status = command.execute();

                if (status == PaymentStatus.SUCCESS) {
                    log.info("Payment succeeded");
                    return status;
                }

            } catch (Exception e) {
                log.error("Error executing payment command", e);
            }

            attempt++;

            try {
                Thread.sleep(1000L * attempt); // exponential backoff
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Retry interrupted");
                return PaymentStatus.FAILED;
            }
        }

        log.warn("Payment failed after {} retries", MAX_RETRY);
        return PaymentStatus.FAILED;
    }
}
