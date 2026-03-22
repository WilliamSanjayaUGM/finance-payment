package com.learn.finance_payment.visitor;

import com.learn.finance_payment.strategy.PaymentCreditCardProcessor;
import com.learn.finance_payment.strategy.PaymentPointProcessor;
import com.learn.finance_payment.strategy.PaymentTransferProcesor;
import com.learn.finance_payment.strategy.PaymentVirtualAccountProcessor;

public interface PaymentVisitor {
	void visit(PaymentCreditCardProcessor creditCard);
	void visit(PaymentPointProcessor point);
	void visit(PaymentTransferProcesor transferBalance);
	void visit(PaymentVirtualAccountProcessor virtualAccount);
}
