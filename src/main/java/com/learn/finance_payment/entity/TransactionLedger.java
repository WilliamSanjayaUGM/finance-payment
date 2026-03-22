package com.learn.finance_payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "transaction_ledger", indexes = {
		@Index(name = "idx_idempotency_key", columnList = "idempotency_key")
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionLedger {
	@Id
	@Builder.Default
	private UUID id = UUID.randomUUID();
	
	@Column(name = "amount", nullable = false)
	private BigDecimal amount;
	
	@Column(name = "user_id", nullable = false, length = 35)
	private UUID userId;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "payment_method")
	private PaymentMethod paymentMethod;
	
	@Column(name = "wallet_reference_id")
	private String walletReferenceId;
	
	@Column(name = "merchant_code", nullable = false, length = 35)
	private UUID merchantCode;
	
	@Column(name = "idempotency_key", nullable = false, length = 35, unique = true)
	private String idempotencyKey;
	
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private PaymentStatus status;
	
	@Column(name = "additional_info", nullable = true, length = 80)
	private String additionalInfo;
	
	@PrePersist
	public void prePersist() {
		this.createdAt = LocalDateTime.now();
	}
}
