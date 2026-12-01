package com.banking.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banking.model.OtpVerificationEntity;

public interface OtpVerification extends JpaRepository<OtpVerificationEntity, Long> {

}
