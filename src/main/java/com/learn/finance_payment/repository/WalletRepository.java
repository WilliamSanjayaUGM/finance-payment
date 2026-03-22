package com.learn.finance_payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.learn.finance_payment.entity.Wallet;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID>{
	Optional<Wallet> findByUserIdAndActive(UUID userId, boolean active);
}
