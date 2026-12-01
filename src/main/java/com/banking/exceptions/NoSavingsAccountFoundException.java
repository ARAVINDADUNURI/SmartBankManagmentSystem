package com.banking.exceptions;

public class NoSavingsAccountFoundException extends RuntimeException {
	
	public NoSavingsAccountFoundException(String message) {
		super(message);
	}

}
