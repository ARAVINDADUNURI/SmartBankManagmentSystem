package com.banking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dto.OtpVerificationRequestDTO;
import com.banking.dto.OtpVerificationResponseDTO;
import com.banking.service.OtpVerificationService;

@RestController
@RequestMapping("/otp")
public class OtpVerificationController {
	
	@Autowired
	private OtpVerificationService otpVerificationService;
	
	
	@PostMapping("/generate")
	public ResponseEntity<OtpVerificationResponseDTO> generateOtp(@RequestBody OtpVerificationRequestDTO requestDTO) {

	    OtpVerificationResponseDTO responseDto = otpVerificationService.generateOtp(requestDTO);

	    return ResponseEntity.ok(responseDto);
	}
	
	@PostMapping("/verify")
	public ResponseEntity<OtpVerificationResponseDTO> verifyOtp(@RequestParam String mobileNumber,@RequestParam String otp,@RequestParam Long otpId) {

	    OtpVerificationResponseDTO response = otpVerificationService.verifyOtp(mobileNumber, otp, otpId);

	    return ResponseEntity.ok(response);
	}

}
