package com.learn.finance_payment.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.util.ObjectUtils;

import com.learn.finance_payment.entity.TransactionLedger;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.model.PaymentResult;
import com.learn.finance_payment.repository.TransactionLedgerRespoitory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public abstract class AbstractPaymentProcessor implements PaymentStrategy{
	
	private final TransactionLedgerRespoitory transactionLedgerRespoitory;
	
	protected static final int MAX_RETRY = 3;
	
	@Override
	public PaymentResult proccess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey) {
		validate(userId, amount);
		
		getLedgerByIdempotencyKey(userId, amount, merchantCode, idempotencyKey);
		
		PaymentResult result = doProcess(userId, amount, merchantCode, idempotencyKey);
		
		afterProcess(userId, result, idempotencyKey);
		
		return result;
	}
	
	protected void validate(UUID userId, BigDecimal amount) {
        
    }
	
	protected abstract PaymentResult doProcess(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey);
	
	protected abstract PaymentMethod getMethodStrategy();
	
	protected void afterProcess(UUID userId, PaymentResult result, String idempotencyKey) {
		log.info("Audit log for userID: {}",userId);
		if(!ObjectUtils.isEmpty(result.getWalletReferenceId())) {
			transactionLedgerRespoitory.updateByIdempotencyKey(result.getStatus(), result.getWalletReferenceId(), idempotencyKey);
		}
	}
	
	protected TransactionLedger getLedgerByIdempotencyKey(UUID userId, BigDecimal amount, UUID merchantCode ,String idempotencyKey) {
		try {
			TransactionLedger ledger = TransactionLedger.builder()
					.userId(userId)
					.amount(amount)
					.merchantCode(merchantCode)
					.idempotencyKey(idempotencyKey)
					.paymentMethod(getMethodStrategy())
					.status(PaymentStatus.IN_PROGRESS)
					.build();
			
			return transactionLedgerRespoitory.saveAndFlush(ledger);
		} catch(DataIntegrityViolationException e) {
			log.info("Duplicate idempotencyKey detected: {}", idempotencyKey);

	        return transactionLedgerRespoitory
	                .findByIdempotencyKey(idempotencyKey)
	                .orElseThrow(() ->
	                        new IllegalStateException("Ledger exists but cannot be loaded"));
		}
		
	}
}
