package com.banking.service;

import com.banking.dto.LoginRequestDTO;
import com.banking.dto.LoginResponseDTO;

public interface AuthenticationService {
	
	LoginResponseDTO login(LoginRequestDTO requestDTO);

}
