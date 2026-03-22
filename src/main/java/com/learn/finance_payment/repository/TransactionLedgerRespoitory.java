package com.learn.finance_payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.learn.finance_payment.entity.TransactionLedger;
import com.learn.finance_payment.enums.PaymentStatus;

import jakarta.transaction.Transactional;

@Repository
public interface TransactionLedgerRespoitory extends JpaRepository<TransactionLedger, UUID>{
	
	Optional<TransactionLedger> findByIdempotencyKey (String idempotencyKey);
	
	@Modifying
	@Transactional
	@Query(value = """
	    UPDATE transaction_ledger
	    SET wallet_reference_id = :walletReferenceId,
	        status = :status
	    WHERE idempotency_key = :idempotencyKey
	""", nativeQuery = true)
	int updateByIdempotencyKey(
	        PaymentStatus status,
	        String walletReferenceId,
	        String idempotencyKey
	);
}
