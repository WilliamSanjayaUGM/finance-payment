package com.learn.finance_payment.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learn.finance_payment.entity.TransactionLedger;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.model.TransactionRequestDto;
import com.learn.finance_payment.repository.TransactionLedgerRespoitory;
import com.learn.finance_payment.utility.RateLimitter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
	
	private final PaymentOrchestrator orchestrator;
	private final TransactionLedgerRespoitory ledgerRespoitory;
	
	private final RateLimitter rateLimitter;
	
	public PaymentStatus processPayment(TransactionRequestDto request, String idempotencyKey) {
		if(!rateLimitter.allowRequest(request.getUserId())) {
			log.info("Request pass the rate limit for user {}", request.getUserId());
			return PaymentStatus.FAILED;
		}
		
		Optional<TransactionLedger> ledgerOptional = ledgerRespoitory.findByIdempotencyKey(idempotencyKey);
		
		if(ledgerOptional.isPresent()) {
			return ledgerOptional.get().getStatus();
		}
		
		orchestrator.handlePayment(request, idempotencyKey);
		return PaymentStatus.IN_PROGRESS;
		
	}
}
