package com.banking.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtpVerificationResponseDTO {
	
	private Long otpId;
	
	private String email;
	
	private String purpose;
	
	private Boolean veried;
	
	private String message;

}
