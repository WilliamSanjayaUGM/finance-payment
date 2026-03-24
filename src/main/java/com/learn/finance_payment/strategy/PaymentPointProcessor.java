package com.learn.finance_payment.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import com.learn.finance_payment.entity.Wallet;
import com.learn.finance_payment.entity.WalletPoint;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.handler.PointPaymentHandler;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.repository.TransactionLedgerRespoitory;
import com.learn.finance_payment.repository.WalletPointRepository;
import com.learn.finance_payment.repository.WalletRepository;
import com.learn.finance_payment.visitor.PaymentVisitor;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PaymentPointProcessor extends AbstractPaymentProcessor{
	
	private final WalletRepository walletRepository;
	private final WalletPointRepository walletPointRepository;
	
	public PaymentPointProcessor(TransactionLedgerRespoitory transactionLedgerRespoitory, WalletPointRepository walletPointRepository
			, WalletRepository walletRepository) {
		super(transactionLedgerRespoitory);
		this.walletPointRepository = walletPointRepository;
		this.walletRepository = walletRepository;
	}
	
	@Override
	public PaymentMethod getMethod() {
		return PaymentMethod.POINT;
	}

	@Override
	@Transactional
	protected PaymentResult doProcess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey) {
		int attempt = 0;
		
		while(attempt < MAX_RETRY) {
			try {
				Wallet wallet = walletRepository.findByUserIdAndActive(userId, true)
						.orElseThrow(() -> new RuntimeException("Wallet not found"));

			    WalletPoint point = wallet.getWalletPoint();
				
				BigDecimal balance = point.getAmount();
		        BigDecimal deducted = balance.min(amount);

		        if (deducted.compareTo(BigDecimal.ZERO) > 0) {
		            point.setAmount(balance.subtract(deducted));
		            walletPointRepository.saveAndFlush(point);
		        }

		        return PaymentResult.builder()
		                .deductedAmount(deducted)
		                .status(PaymentStatus.SUCCESS)
		                .walletReferenceId(point.getId().toString())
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
		return new PointPaymentHandler(this);
	}
}
