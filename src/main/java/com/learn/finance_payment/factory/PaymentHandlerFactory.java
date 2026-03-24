package com.learn.finance_payment.factory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.handler.CreditCardPaymentHandler;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.PointPaymentHandler;
import com.learn.finance_payment.handler.TransferPaymentHandler;
import com.learn.finance_payment.handler.VirtualAccountPaymentHandler;
import com.learn.finance_payment.strategy.PaymentStrategy;

//@Component
//public class PaymentHandlerFactory {
//	private final Map<PaymentMethod, Function<PaymentStrategy, PaymentHandler>> registry = new HashMap<>();
//	
//	public PaymentHandlerFactory() {
//		registry.put(PaymentMethod.POINT, PointPaymentHandler::new);
//        registry.put(PaymentMethod.CREDIT_CARD, CreditCardPaymentHandler::new);
//        registry.put(PaymentMethod.TRANSFER, TransferPaymentHandler::new);
//        registry.put(PaymentMethod.VIRTUAL_ACCOUNT, VirtualAccountPaymentHandler::new);
//	}
//	
//	public PaymentHandler create(PaymentStrategy strategy) {
//		Function<PaymentStrategy, PaymentHandler> creator = registry.get(strategy.getMethod());
//		
//		if(ObjectUtils.isEmpty(creator)) {
//			throw new IllegalArgumentException(
//                    "Unsupported payment method: " + strategy.getMethod());
//		}
//		
//		return creator.apply(strategy);
//	}
//}
