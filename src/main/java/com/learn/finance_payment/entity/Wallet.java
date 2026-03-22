package com.learn.finance_payment.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "wallet")
public class Wallet {
	@Id
	@Builder.Default
	private UUID id = UUID.randomUUID();
	
	@Column(name = "user_id",nullable = false, length = 35)
	private UUID userId;
	
	@Column(name = "virtual_account_number", nullable = false)
    private String virtualAccountNumber;
	
	@Column(name = "last_updated_time",nullable = false)
	private LocalDateTime lastUpdatedTime;
	
	@Column(name = "active")
	@Builder.Default
	private boolean active = true;
	
	@OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "wallet_balance_id", referencedColumnName = "id")
    private WalletBalance walletBalance;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "wallet_point_id", referencedColumnName = "id")
    private WalletPoint walletPoint;

    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WalletCreditCard> walletCreditCards;
    
    @PrePersist
    @PreUpdate
	public void updateTimestamp() {
		this.lastUpdatedTime = LocalDateTime.now();
	}
}
