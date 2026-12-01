package com.banking.exceptions;

public class LoanIsNotApprovedException extends RuntimeException {
	
	public LoanIsNotApprovedException(String message) {
		super(message);
	}

}
