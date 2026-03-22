package com.learn.finance_payment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learn.finance_payment.command.PaymentCommand;
import com.learn.finance_payment.command.ProcessPaymentCommand;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.factory.PaymentMethodFactory;
import com.learn.finance_payment.handler.CreditCardPaymentHandler;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.PointWalletPaymentHandler;
import com.learn.finance_payment.handler.VirtualAccountPaymentHandler;
import com.learn.finance_payment.model.TransactionRequestDto;
import com.learn.finance_payment.service.composite.SplitPaymentStrategy;
import com.learn.finance_payment.strategy.PaymentStrategy;
import com.learn.finance_payment.strategy.decorator.LoggingPaymentDecorator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentOrchestrator {
	
	private final PaymentMethodFactory factory;
	private final PaymentCommandQueue queue;
	
	public void handlePayment(TransactionRequestDto request, String idempotencyKey) {
		
		PaymentStrategy point = new LoggingPaymentDecorator(factory.getProcessor(PaymentMethod.POINT));
		PaymentStrategy transfer = new LoggingPaymentDecorator(factory.getProcessor(PaymentMethod.TRANSFER));
		
		PaymentStrategy splitPayment = new SplitPaymentStrategy(List.of(point, transfer));
		
		PaymentStrategy creditCard = new LoggingPaymentDecorator(factory.getProcessor(PaymentMethod.CREDIT_CARD));
		PaymentStrategy virtualAccount = new LoggingPaymentDecorator(factory.getProcessor(PaymentMethod.VIRTUAL_ACCOUNT));
		
		PaymentHandler walletPaymentHandler = new PointWalletPaymentHandler(splitPayment);
		PaymentHandler ccHandler = new CreditCardPaymentHandler(creditCard);
		PaymentHandler vaHandler = new VirtualAccountPaymentHandler(virtualAccount);
		walletPaymentHandler.setNext(ccHandler).setNext(vaHandler);
		
		PaymentCommand command = new ProcessPaymentCommand(request.getUserId(), request.getAmount(), walletPaymentHandler, 
				request.getPaymentMethod(), request.getMerchantCode(), idempotencyKey);
		boolean accepted = queue.submit(command);
		if (!accepted) {
            throw new RuntimeException("System overloaded. Try again later."); // or 429
        }
	}
}
