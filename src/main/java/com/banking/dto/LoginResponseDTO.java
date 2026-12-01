package com.banking.dto;

import com.banking.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
	
	private String accessToken;
	
	private String tokenType;
	
	private Long customerId;
	
	private String email;
	
	private Role role;
	
	private Long expiresIn;

}
