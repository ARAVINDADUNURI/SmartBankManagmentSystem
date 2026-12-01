package com.banking.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dto.AccountBalanceResponseDTO;
import com.banking.dto.AccountRequestDTO;
import com.banking.dto.AccountResponseDTO;
import com.banking.dto.UpdateAccountBalanceDTO;
import com.banking.dto.UpdateAccountRequestDTO;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;

@RestController
@RequestMapping("/Account")
public class AccountDetailsController {
	
	@Autowired
	AccountService accountService;
	
	@Autowired
	CustomerService customerService;
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/create")
	public ResponseEntity addAccount(@RequestBody AccountRequestDTO accountRequestDTO ) {
	AccountResponseDTO accountResponseDTO = accountService.createAccount(accountRequestDTO);
	return new ResponseEntity(accountResponseDTO, HttpStatus.CREATED);
	}
	
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@GetMapping("/byId/{accountId}")
	public ResponseEntity getAccountById(@PathVariable Long accountId) {
		AccountResponseDTO accountById = accountService.getAccountById(accountId);
		return ResponseEntity.ok(accountById);
	}
	
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@GetMapping("/byAccNo/{accountNumber}")
	public ResponseEntity GetAccountByAccountNumber(@PathVariable String accountNumber) {
		AccountResponseDTO accountByAccountNumber = accountService.getAccountByAccountNumber(accountNumber);
		return ResponseEntity.ok(accountByAccountNumber);
	}
	
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@GetMapping("/byUpi/{upiId}")
	public ResponseEntity getAccountByUpiId(@PathVariable String upiId) {
		AccountResponseDTO accountByUpiId = accountService.getAccountByUpiId(upiId);
		return ResponseEntity.ok(accountByUpiId);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/getAll")
	public ResponseEntity getAllAccounts() {
		List<AccountResponseDTO> accountResponseDTO = accountService.getAllAccounts();
		return ResponseEntity.ok(accountResponseDTO);
	}
	
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@GetMapping("/byAccId/{accountId}")
	public ResponseEntity getAccountBalanceById(@PathVariable Long accountId) {
		AccountBalanceResponseDTO accountbalanceById = accountService.getAccountBalance(accountId);
		return ResponseEntity.ok(accountbalanceById);
	}
	
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@GetMapping("/accByCustomerId/{customerId}")
	public ResponseEntity getAccountsByCustomerId(@PathVariable Long customerId) {
		List<AccountResponseDTO> accountsByCustomerId = accountService.getAccountsByCustomerId(customerId);
		return ResponseEntity.ok(accountsByCustomerId);
	}
	
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@PutMapping("/updateById/{accountId}")
	public AccountResponseDTO updateAccountById(@PathVariable Long accountId,@RequestBody UpdateAccountRequestDTO accountRequestDTO) {
		return accountService.updateAccount(accountId, accountRequestDTO);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/updateBalanceById/{accountId}")
	public AccountBalanceResponseDTO updateAccountBalanceById(@PathVariable Long accountId, @RequestBody UpdateAccountBalanceDTO accountBalanceDTO) {
		return accountService.updateAccountBalance(accountId, accountBalanceDTO);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PatchMapping("/block/{accountId}")
	public ResponseEntity<AccountResponseDTO> blockAccount(@PathVariable Long accountId){
		AccountResponseDTO responseDTO = accountService.blockAccount(accountId);
		return ResponseEntity.ok(responseDTO);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PatchMapping("/close/{accountId}")
	public ResponseEntity<AccountResponseDTO> closeAccount(@PathVariable Long accountId){
		AccountResponseDTO  responseDTO = accountService.closeAccount(accountId);
		return ResponseEntity.ok(responseDTO);
	}
	
	
}
