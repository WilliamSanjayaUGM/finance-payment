package com.learn.finance_payment.strategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.entity.WalletCreditCard;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.CreditCardPaymentHandler;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.PointPaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.repository.TransactionLedgerRespoitory;
import com.learn.finance_payment.repository.WalletCreditCardRepository;
import com.learn.finance_payment.visitor.PaymentVisitor;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PaymentCreditCardProcessor extends AbstractPaymentProcessor{
	
	private final WalletCreditCardRepository walletCreditCardRepository;
	
	public PaymentCreditCardProcessor(TransactionLedgerRespoitory transactionLedgerRespoitory, WalletCreditCardRepository walletCreditCardRepository) {
		super(transactionLedgerRespoitory);
		this.walletCreditCardRepository = walletCreditCardRepository;
	}

	@Override
	public PaymentMethod getMethod() {
		return PaymentMethod.CREDIT_CARD;
	}

	@Override
	@Transactional
	protected PaymentResult doProcess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey) {
		List<WalletCreditCard> cards = walletCreditCardRepository.findByWallet_UserIdAndWallet_ActiveAndSelectedDefault(
				userId, true, true);
		
		if (cards.size() != 1) {
	        return PaymentResult.builder()
	                .deductedAmount(BigDecimal.ZERO)
	                .walletReferenceId(null)
	                .status(PaymentStatus.FAILED)
	                .build();
	    }

	    WalletCreditCard cc = cards.getFirst();

	    cc.setLoanAmount(cc.getLoanAmount().add(amount));
	    walletCreditCardRepository.save(cc);

	    return PaymentResult.builder()
	            .deductedAmount(amount)
	            .walletReferenceId(cc.getId().toString())
	            .status(PaymentStatus.SUCCESS)
	            .build();
	}

	@Override
	public void accept(PaymentVisitor visitor) {
		visitor.visit(this);
	}

	@Override
	protected PaymentMethod getMethodStrategy() {
		return getMethod();
	}
	
	@Override
	public PaymentHandler createHandler() {
		return new CreditCardPaymentHandler(this);
	}
}
