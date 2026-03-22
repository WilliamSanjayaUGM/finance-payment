package com.learn.finance_payment.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.learn.finance_payment.entity.WalletPoint;

@Repository
public interface WalletPointRepository extends JpaRepository<WalletPoint, UUID>{
}
