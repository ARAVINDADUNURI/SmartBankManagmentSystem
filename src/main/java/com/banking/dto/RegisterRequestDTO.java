package com.banking.dto;

import java.time.LocalDate;

import com.banking.enums.Gender;
import com.banking.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequestDTO {
	
	private String firstName;
	
	private String lastName; 
	
	private String email;
	
	private Long mobileNumber;
	
	private String password;
	
	private LocalDate dateOfBirth;
	
	private Gender	gender;
	
	private String address;
	
	private String city;
	
	private String state;
	
	private Integer pinCode;
	
	private String panNumber;
	
	private String aadharNumber;

	public Role role;

}
