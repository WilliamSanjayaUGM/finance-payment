package com.learn.finance_payment.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.learn.finance_payment.entity.Wallet;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.VirtualAccountPaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.repository.TransactionLedgerRespoitory;
import com.learn.finance_payment.repository.WalletRepository;
import com.learn.finance_payment.visitor.PaymentVisitor;

@Component
public class PaymentVirtualAccountProcessor extends AbstractPaymentProcessor {
	
	private final WalletRepository walletRepository;
	
	public PaymentVirtualAccountProcessor(TransactionLedgerRespoitory transactionLedgerRespoitory, WalletRepository walletRepository) {
		super(transactionLedgerRespoitory);
		this.walletRepository = walletRepository;
	}
	
	@Override
	public PaymentMethod getMethod() {
		return PaymentMethod.VIRTUAL_ACCOUNT;
	}

	@Override
	protected PaymentResult doProcess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey) {
		Wallet wallet = walletRepository.findByUserIdAndActive(userId, true).orElseThrow(
				()-> new RuntimeException("Wallet for user: "+ userId+" not found"));
		
		return PaymentResult.builder()
				.walletReferenceId(wallet.getVirtualAccountNumber())
				.deductedAmount(amount)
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
		return new VirtualAccountPaymentHandler(this);
	}
}
