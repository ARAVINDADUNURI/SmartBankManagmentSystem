package com.banking.service;

import com.banking.dto.OtpVerificationRequestDTO;
import com.banking.dto.OtpVerificationResponseDTO;

public interface OtpVerificationService {
	
	public OtpVerificationResponseDTO generateOtp(OtpVerificationRequestDTO requestDTO);	
	
	public OtpVerificationResponseDTO verifyOtp(String mobileNumber, String otp, Long otpId);
	
}
