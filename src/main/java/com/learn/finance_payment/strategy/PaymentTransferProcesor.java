package com.learn.finance_payment.strategy;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.learn.finance_payment.entity.Wallet;
import com.learn.finance_payment.entity.WalletBalance;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.CreditCardPaymentHandler;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.TransferPaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.repository.TransactionLedgerRespoitory;
import com.learn.finance_payment.repository.WalletBalanceRepository;
import com.learn.finance_payment.repository.WalletRepository;
import com.learn.finance_payment.visitor.PaymentVisitor;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PaymentTransferProcesor extends AbstractPaymentProcessor{
	
	private final WalletRepository walletRepository;
	private final WalletBalanceRepository walletBalanceRepository;
	
	public PaymentTransferProcesor(TransactionLedgerRespoitory transactionLedgerRespoitory,WalletRepository walletRepository
			, WalletBalanceRepository walletBalanceRepository) {
		super(transactionLedgerRespoitory);
		this.walletRepository = walletRepository;
		this.walletBalanceRepository = walletBalanceRepository;
	}
	
	@Override
	public PaymentMethod getMethod() {
		return PaymentMethod.TRANSFER;
	}

	@Override
	@Transactional
	protected PaymentResult doProcess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey) {
		int attempt = 0;
		
		while(attempt < MAX_RETRY) {
			try {
				Wallet wallet = walletRepository.findByUserIdAndActive(userId, true)
						.orElseThrow(() -> new RuntimeException("Wallet not found"));

		        WalletBalance balance = wallet.getWalletBalance();

		        BigDecimal currentBalance = balance.getAmount();
		        BigDecimal deducted = currentBalance.min(amount);

		        if (deducted.compareTo(BigDecimal.ZERO) > 0) {
		            balance.setAmount(currentBalance.subtract(deducted));
		            walletBalanceRepository.saveAndFlush(balance);
		        }

		        return PaymentResult.builder()
		                .deductedAmount(deducted)
		                .status(PaymentStatus.SUCCESS)
		                .walletReferenceId(balance.getId().toString())
		                .build();
			} catch (ObjectOptimisticLockingFailureException e) {

	            attempt++;

	            log.warn("Optimistic lock conflict. Retry attempt {}", attempt);

	            try {
	                Thread.sleep(50L * attempt);
	            } catch (InterruptedException ignored) {
	            	Thread.currentThread().interrupt();
	            }

	        }
		}
		throw new RuntimeException("Wallet deduction failed after retries");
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
		return new TransferPaymentHandler(this);
	}
}
