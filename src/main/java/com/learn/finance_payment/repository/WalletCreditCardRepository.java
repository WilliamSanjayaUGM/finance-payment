package com.learn.finance_payment.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.learn.finance_payment.entity.WalletCreditCard;

@Repository
public interface WalletCreditCardRepository extends JpaRepository<WalletCreditCard, UUID>{
	
	List<WalletCreditCard> findByWallet_UserIdAndWallet_ActiveAndSelectedDefault(
            UUID userId,
            Boolean active,
            Boolean selectedDefault
    );
}
