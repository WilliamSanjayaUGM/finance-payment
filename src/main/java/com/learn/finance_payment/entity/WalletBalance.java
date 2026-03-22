package com.learn.finance_payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Table(name = "wallet_balance")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletBalance{
	
	@Id
    @Builder.Default
    private UUID id = UUID.randomUUID();
	
	@Column(name = "amount", nullable = false, precision = 19, scale = 4)
	private BigDecimal amount;
	
	@Column(name = "currency", nullable = false)
	private String currency;
	
	@Column(name = "last_updated_time", nullable = false)
    private LocalDateTime lastUpdatedTime;
	
	@Version
	private Long version;
	
	@PrePersist
    @PreUpdate
	public void updateTimestamp() {
		this.lastUpdatedTime = LocalDateTime.now();
	}
}
