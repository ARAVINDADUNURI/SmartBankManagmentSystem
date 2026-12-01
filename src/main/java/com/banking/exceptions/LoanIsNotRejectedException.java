package com.banking.exceptions;

public class LoanIsNotRejectedException extends RuntimeException {
	
	public LoanIsNotRejectedException(String message) {
		super(message);
	}

}
