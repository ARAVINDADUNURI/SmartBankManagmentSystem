package com.banking.exceptions;

public class TransactionsNotFoundException extends RuntimeException {
	
	public TransactionsNotFoundException(String message) {
		super(message);
	}

}
