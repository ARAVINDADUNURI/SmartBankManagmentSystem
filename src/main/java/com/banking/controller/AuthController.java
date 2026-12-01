package com.banking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dao.CustomerRepository;
import com.banking.dto.LoginRequestDTO;
import com.banking.dto.LoginResponseDTO;
import com.banking.model.Customer;
import com.banking.security.JwtService;
import com.banking.service.AuthenticationService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	
	@Autowired
	CustomerRepository customerRepository;
	
	@Autowired
	PasswordEncoder passwordEncoder;
	
	@Autowired
	AuthenticationManager authenticationManager;
	
	@Autowired
	JwtService jwtService;
	
	@Autowired
	AuthenticationService authenticationService;
	
	@PostMapping("/signUp")
	public Customer SignUp(@RequestBody Customer customer) {
		
		String encodedPassword = passwordEncoder.encode(customer.getPassword());
		
		customer.setPassword(encodedPassword);
		
		Customer savedCustomer = customerRepository.save(customer);
		return savedCustomer;
	}
	
	@PostMapping("/login")
	public ResponseEntity<LoginResponseDTO> login(
	        @RequestBody LoginRequestDTO request) {

	    LoginResponseDTO response = authenticationService.login(request);

	    return ResponseEntity.ok(response);
	}

}
