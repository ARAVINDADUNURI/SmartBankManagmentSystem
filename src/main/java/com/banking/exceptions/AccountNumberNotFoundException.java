package com.banking.exceptions;

public class AccountNumberNotFoundException extends RuntimeException {
	
	public AccountNumberNotFoundException(String message) {
		super(message);
	}

}
