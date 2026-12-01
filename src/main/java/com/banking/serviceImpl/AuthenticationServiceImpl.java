package com.banking.serviceImpl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.banking.dto.LoginRequestDTO;
import com.banking.dto.LoginResponseDTO;
import com.banking.security.CustomerUserDetails;
import com.banking.security.JwtService;
import com.banking.service.AuthenticationService;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
	
	private final AuthenticationManager authenticationManager;
	private JwtService jwtService;
	
	public AuthenticationServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}	

	@Override
	public LoginResponseDTO login(LoginRequestDTO requestDTO) {

		 Authentication authentication = authenticationManager.authenticate(
				 														new UsernamePasswordAuthenticationToken(
				 																requestDTO.getEmail(), requestDTO.getPassword()));
			
		 UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		 
		 String token = jwtService.generateToken(userDetails.getUsername());
		 
		 CustomerUserDetails customerUserDetails = (CustomerUserDetails) userDetails;
		 return new LoginResponseDTO(
			        token,
			        "Bearer",
			        customerUserDetails.getCustomerId(),
			        customerUserDetails.getUsername(),
			        customerUserDetails.getCustomer().getRole(),
			        900000L
			);
	}

}
