package com.learn.finance_payment.visitor;

import com.learn.finance_payment.strategy.PaymentCreditCardProcessor;
import com.learn.finance_payment.strategy.PaymentPointProcessor;
import com.learn.finance_payment.strategy.PaymentTransferProcesor;
import com.learn.finance_payment.strategy.PaymentVirtualAccountProcessor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FeeCalculationVisitor implements PaymentVisitor{

	@Override
	public void visit(PaymentCreditCardProcessor creditCard) {
		log.info("Credit card fee 3%");
	}

	@Override
	public void visit(PaymentPointProcessor point) {
		log.info("Point fee 0%");
	}

	@Override
	public void visit(PaymentTransferProcesor transferBalance) {
		log.info("Transfer fee 2.5%");
		
	}

	@Override
	public void visit(PaymentVirtualAccountProcessor virtualAccount) {
		log.info("VA fee 2%");
	}

}
