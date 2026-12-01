package com.banking.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(AccountNotFoundException.class)
	public ResponseEntity<String> handleAccountNotFoundException(AccountNotFoundException accountNotFoundException){
		return new ResponseEntity<>(accountNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(AccountNumberNotFoundException.class)
	public ResponseEntity<String> handleAccountNumberNotFoundException(AccountNumberNotFoundException accountNumberNotFoundException){
		return new ResponseEntity<>(accountNumberNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(UPINotFoundException.class)
	public ResponseEntity<String> handleUPINotFoundException(UPINotFoundException upiNotFoundException){
		return new ResponseEntity<>(upiNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(AccountStatusFoundException.class)
	public ResponseEntity<String> handleAccountStatusFoundException(AccountStatusFoundException accountStatusFoundException){
		return new ResponseEntity<>(accountStatusFoundException.getMessage(), HttpStatus.FOUND);
	}
	
	@ExceptionHandler(CustomerNotFoundException.class)
	public ResponseEntity<String> handleCustomerNotFoundException(CustomerNotFoundException customerNotFoundException){
		return new ResponseEntity<>(customerNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(CustomerStatusFoundException.class)
	public ResponseEntity<String> handleCustomerStatusFoundException(CustomerStatusFoundException customerStatusFoundException){
		return new ResponseEntity<>(customerStatusFoundException.getMessage(), HttpStatus.FOUND);
	}
	
	@ExceptionHandler(FraudAlertNotFoundException.class)
	public ResponseEntity<String> handleFraudAlertNotFoundException(FraudAlertNotFoundException fraudAlertNotFoundException){
		return new ResponseEntity<>(fraudAlertNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(LoanNotFoundException.class)
	public ResponseEntity<String> handleLoanNotFoundException(LoanNotFoundException loanNotFoundException){
		return new ResponseEntity<>(loanNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(LoanIsNotApprovedException.class)
	public ResponseEntity<String> handleLoanIsNotApprovedException(LoanIsNotApprovedException loanIsNotApprovedException){
		return new ResponseEntity<>(loanIsNotApprovedException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(LoanIsNotRejectedException.class)
	public ResponseEntity<String> handleLoanIsNotRejectedException(LoanIsNotRejectedException loanIsNotRejectedException){
		return new ResponseEntity<>(loanIsNotRejectedException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(NoSavingsAccountFoundException.class)
	public ResponseEntity<String> handleNoSavingsAccountFoundException(NoSavingsAccountFoundException noSavingsAccountFoundException){
		return new ResponseEntity<>(noSavingsAccountFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(TransactionsNotFoundException.class)
	public ResponseEntity<String> handleTransactionsNotFoundException(TransactionsNotFoundException transactionsNotFoundException){
		return new ResponseEntity<>(transactionsNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(InsufficientBalanceException.class)
	public ResponseEntity<String> handleInsufficientBalanceException(InsufficientBalanceException insufficientBalanceException){
		return new ResponseEntity<>(insufficientBalanceException.getMessage(), HttpStatus.NO_CONTENT);
	}
	
	@ExceptionHandler(OtpNotFoundException.class)
	public ResponseEntity<String> handleOtpNotFoundException(OtpNotFoundException otpNotFoundException){
		return new ResponseEntity<>(otpNotFoundException.getMessage(), HttpStatus.NOT_FOUND);
	}
}
