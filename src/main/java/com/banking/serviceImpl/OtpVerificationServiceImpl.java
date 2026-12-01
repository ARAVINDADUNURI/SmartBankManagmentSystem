package com.banking.serviceImpl;

import java.time.LocalDateTime;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.banking.dao.CustomerRepository;
import com.banking.dao.OtpVerification;
import com.banking.dto.OtpVerificationRequestDTO;
import com.banking.dto.OtpVerificationResponseDTO;
import com.banking.exceptions.CustomerNotFoundException;
import com.banking.exceptions.OtpNotFoundException;
import com.banking.model.Customer;
import com.banking.model.OtpVerificationEntity;
import com.banking.service.OtpVerificationService;
import com.banking.service.SavingsService;
import com.twilio.rest.verify.v2.service.VerificationCheck;

@Service
public class OtpVerificationServiceImpl implements OtpVerificationService {
	
	public static final Logger log = LoggerFactory.getLogger(SavingsService.class);

	
	@Autowired
	OtpVerification otpVerificationRepository;
	
	@Autowired
	CustomerRepository customerRepository;
	
	@Autowired
	TwilioServiceImpl twilioService;


@Override
public OtpVerificationResponseDTO generateOtp(
        OtpVerificationRequestDTO verificationRequestDTO) {

    // 1. Fetching Customer From database
    Customer customer = customerRepository.findById(verificationRequestDTO.getCustomer().getCustomerId())
    		.orElseThrow(() -> new CustomerNotFoundException("Customer not found with the provided customerId: "+ verificationRequestDTO.getCustomer().getCustomerId()));

    // 2. Get customer mobile number
    String mobileNumber = customer.getMobileNumber().toString();

    // 3. Send OTP through Twilio
    String status = twilioService.sendOtp(mobileNumber);

    // 4. Create OTP verification entity
    OtpVerificationEntity verificationEntity = new OtpVerificationEntity();

    verificationEntity.setEmail(customer.getEmail());
    verificationEntity.setPurpose("OTP_VERIFICATION");
    verificationEntity.setVerfied(false);
    verificationEntity.setCreatedAt(LocalDateTime.now());

    // 5. Save verification details
    OtpVerificationEntity savedOtp = otpVerificationRepository.save(verificationEntity);

    // 6. Prepare response
    OtpVerificationResponseDTO responseDTO = new OtpVerificationResponseDTO();

    responseDTO.setOtpId(savedOtp.getOtpId());
    responseDTO.setEmail(savedOtp.getEmail());
    responseDTO.setPurpose(savedOtp.getPurpose());
    responseDTO.setVeried(false);
    responseDTO.setMessage("OTP sent successfully. Twilio status: " + status);

    return responseDTO;
}

@Override
public OtpVerificationResponseDTO verifyOtp(
        String mobileNumber, String otp, Long otpId) {

    // 1. Fetch OTP verification record
    OtpVerificationEntity verificationEntity =
            otpVerificationRepository.findById(otpId)
                    .orElseThrow(() -> new RuntimeException(
                            "OTP record not found with ID: " + otpId));

    // 2. Verify OTP through Twilio
    String status = twilioService.verifyOtp(mobileNumber, otp);

    // 3. Prepare response
    OtpVerificationResponseDTO responseDTO =
            new OtpVerificationResponseDTO();

    responseDTO.setOtpId(verificationEntity.getOtpId());
    responseDTO.setEmail(verificationEntity.getEmail());
    responseDTO.setPurpose(verificationEntity.getPurpose());

    // 4. Update verification status
    if ("approved".equalsIgnoreCase(status)) {

        verificationEntity.setVerfied(true);
        otpVerificationRepository.save(verificationEntity);

        responseDTO.setVeried(true);
        responseDTO.setMessage("OTP verified successfully");

    } else {

        responseDTO.setVeried(false);
        responseDTO.setMessage("OTP verification failed. Status: " + status);
    }

    return responseDTO;
}
}
