package com.banking.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.banking.enums.CustomerStatus;
import com.banking.enums.Gender;
import com.banking.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResponseDTO {
	
	
	private Long customerId;
	
	private String firstName;
	
	private String lastName; 
	
	private String email;
	
	private Long mobileNumber;
	
	private LocalDate dateOfBirth; 
	
	private Gender gender;   
	
	private String address;

	private String city;
	
	private String state;   
	
	private Integer pinCode;
	
	private String panNumber;  
	
	private Role role;   
	
	private CustomerStatus status;
	
	private LocalDateTime createdAt;
	
	
}
