package com.learn.finance_payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "wallet_credit_card")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletCreditCard{
	
	@Id
    @Builder.Default
    private UUID id = UUID.randomUUID();
	
	@Column(name = "loan_amount", nullable = false, precision = 19, scale = 4)
	private BigDecimal loanAmount;
	
	@Column(name = "cc_provider", nullable = false)
	private String ccProvider;
	
	@Column(name = "selected_default", nullable = false)
	private boolean selectedDefault;
	
	@Builder.Default
    private boolean active = true;
	
	@Column(name = "last_updated_time", nullable = false)
    private LocalDateTime lastUpdateTime;
	
	@Version
	private Long version;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "wallet_id")
	private Wallet wallet;
	
	@PrePersist
    @PreUpdate
	public void updateTimestamp() {
		this.lastUpdateTime = LocalDateTime.now();
	}
}
