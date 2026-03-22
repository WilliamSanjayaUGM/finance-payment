package com.learn.finance_payment.factory;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.strategy.PaymentStrategy;

@Component
public class PaymentMethodFactory {
	private final Map<PaymentMethod, PaymentStrategy> processors;
	
	public PaymentMethodFactory(List<PaymentStrategy> strategies) {
		this.processors = strategies.stream()
			    .collect(Collectors.toMap(
			        PaymentStrategy::getMethod,
			        Function.identity(),
			        (a, b) -> {
			            throw new IllegalStateException("Duplicate strategy for " + a.getMethod());
			        }
			    ));
	}
	
	public PaymentStrategy getProcessor(PaymentMethod method) {
		PaymentStrategy strategy = processors.get(method);
		if(strategy == null) {
			throw new IllegalArgumentException("Unsupported payment method: " + method);
		}
		return strategy;
	}
}
