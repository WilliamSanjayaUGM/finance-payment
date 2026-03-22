package com.learn.finance_payment.visitor;

import com.learn.finance_payment.strategy.PaymentCreditCardProcessor;
import com.learn.finance_payment.strategy.PaymentPointProcessor;
import com.learn.finance_payment.strategy.PaymentTransferProcesor;
import com.learn.finance_payment.strategy.PaymentVirtualAccountProcessor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuditVisitor implements PaymentVisitor{

	@Override
	public void visit(PaymentCreditCardProcessor creditCard) {
		log.info("Do audit credit card payment");
	}

	@Override
	public void visit(PaymentPointProcessor point) {
		log.info("Do audit point payment");
	}

	@Override
	public void visit(PaymentTransferProcesor transferBalance) {
		log.info("Do audit transfer payment");
	}

	@Override
	public void visit(PaymentVirtualAccountProcessor virtualAccount) {
		log.info("Do audit VA payment");
	}

}
