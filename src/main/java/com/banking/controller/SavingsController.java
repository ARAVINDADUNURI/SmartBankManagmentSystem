package com.banking.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dto.SavingsRequestDTO;
import com.banking.dto.SavingsResponseDTO;
import com.banking.service.SavingsService;

@RestController
@RequestMapping("/savings")
public class SavingsController {
	
	@Autowired
	SavingsService savingsService;
	
	@PreAuthorize("hasRole('CUSTOMER')")
	@PostMapping("/create")
	public ResponseEntity<SavingsResponseDTO> createSavingsAccount(@RequestBody SavingsRequestDTO savingsRequestDTO){
		SavingsResponseDTO savingsAccount = savingsService.createSavingsAccount(savingsRequestDTO);
		return new ResponseEntity(savingsAccount, HttpStatus.CREATED);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
	@GetMapping("/byGoalId/{goalId}")
	public ResponseEntity<SavingsResponseDTO> getSavingsByGoalId(@PathVariable Long goalId){
		SavingsResponseDTO savingsByAccountId = savingsService.getSavingsByGoalId(goalId);
		return ResponseEntity.ok(savingsByAccountId);
		
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/getAll")
	public ResponseEntity<List<SavingsResponseDTO>>getAllSavingsAccounts(){
		List<SavingsResponseDTO> allSavingsAccount = savingsService.getAllSavingsAccount();
		return ResponseEntity.ok(allSavingsAccount);
		
	}
	
	@PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
	@GetMapping("/byCustomerId/{customerId}")
	public ResponseEntity<SavingsResponseDTO> getSavingsAccountByCustomerId(@PathVariable Long customerId){
		SavingsResponseDTO savingsAccountByCustomerId = savingsService.getSavingsAccountByCustomerId(customerId);
		return ResponseEntity.ok(savingsAccountByCustomerId);
	}

	@PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
	@PostMapping("/deposit/{accountId}/{amount}")
	public ResponseEntity<SavingsResponseDTO> depositAmount(@PathVariable Long accountId,@PathVariable BigDecimal amount){
		SavingsResponseDTO depositAmount = savingsService.depositAmount(accountId, amount);
		return ResponseEntity.ok(depositAmount);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
	@PostMapping("/withdraw/{accountId}/{amount}")
	public ResponseEntity<SavingsResponseDTO> withdrawAmount(@PathVariable Long accountId, @PathVariable BigDecimal amount){
		SavingsResponseDTO withDrawAmount = savingsService.withDrawAmount(accountId, amount);
		return ResponseEntity.ok(withDrawAmount);
	}

}
