package com.banking.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banking.model.Savings;

public interface SavingsRepository extends JpaRepository<Savings, Long> {
	Optional<Savings> findByAccount_AccountId(Long accountId);

}
