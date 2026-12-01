package com.banking.dto;

import com.banking.model.Customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtpVerificationRequestDTO {
	
	private String email;
	
	private String purpose;
	
	private Customer customer;

}
