package com.banking.controller;
	import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dto.LoanApplicationRequestDTO;
import com.banking.dto.LoanApprovalDTO;
import com.banking.dto.LoanResponseDTO;
import com.banking.dto.UpdateLoanRequestDTO;
import com.banking.enums.LoanStatus;
import com.banking.service.LoanService;
	@RestController
	@RequestMapping("/loan")
	public class LoanController {
		
		/*
		 * private LoanService loanService; LoanController(LoanService loanService){
		 * this.loanService = loanService; }
		 */
		@Autowired
		LoanService loanService;
		
		@PreAuthorize("hasRole('ADMIN')")
		@PostMapping("/approveLoan/{loanId}")
		public ResponseEntity approveLoan(@RequestBody LoanApprovalDTO approvalDTO ,@PathVariable Long loanId) {
			LoanResponseDTO approveLoan = loanService.approveLoan(approvalDTO, loanId);
			return ResponseEntity.ok(approveLoan);
		}
		
		
		@PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
		@GetMapping("/loanbyId/{loanId}")
		public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long loanId) {
			LoanResponseDTO loanById = loanService.getLoanById(loanId);
			return ResponseEntity.ok(loanById);
		}
		
		@PreAuthorize("hasRole('ADMIN')")
		@GetMapping("/getAllLoans")
		public ResponseEntity getAllLoans() {
			List<LoanResponseDTO> allLoans = loanService.getAllLoans();
			return ResponseEntity.ok(allLoans);
		}
		
		@PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
		@GetMapping("/getLoanByCustomerId/{customerId}")
		public ResponseEntity getLoanByCustomerId(@PathVariable Long customerId) {
			List<LoanResponseDTO> loansByCustomerId = loanService.getLoansByCustomerId(customerId);
			return ResponseEntity.ok(loansByCustomerId);
		}
		
		@PreAuthorize("hasRole('ADMIN')")
		@PostMapping("/rejectLoan/{loanId}")
		public ResponseEntity<LoanResponseDTO> rejectLoan(@PathVariable Long loanId){
			LoanResponseDTO rejectLoan = loanService.rejectLoan(loanId);
			return ResponseEntity.ok(rejectLoan);
		}
		
		@PreAuthorize("hasRole('ADMIN')")
		@PutMapping("/update/{loanId}")
		public LoanResponseDTO updateLoanStatus(@RequestBody UpdateLoanRequestDTO updateLoanRequestDTO, @PathVariable Long loanId) {
			return loanService.updateLoanStatus(loanId, updateLoanRequestDTO);
			
		}
		
		@PreAuthorize("hasRole('ADMIN')")
		@GetMapping("/loansByStatus/{status}")
		public ResponseEntity getLoansByStatus(@PathVariable LoanStatus status) {
			List<LoanResponseDTO> loanByStatus = loanService.getLoanByStatus(status);
			return ResponseEntity.ok(loanByStatus);
		}
		
		@PreAuthorize("hasRole('ADMIN')")
		@PutMapping("/dispurse/{loanId}")
		public ResponseEntity<LoanResponseDTO> dispurseLoan(@PathVariable Long loanId) {
			LoanResponseDTO disbursedLoan = loanService.dispurseLoan(loanId);
			return ResponseEntity.ok(disbursedLoan);
		}
		
		@PreAuthorize("hasRole('CUSTOMER')")
		@PostMapping("/appalyLoan/{customerId}")
		public ResponseEntity<LoanResponseDTO> applayLoan(@RequestBody LoanApplicationRequestDTO loanApplicationRequestDTO, @PathVariable Long customerId){
			LoanResponseDTO applayLoan = loanService.applayLoan(loanApplicationRequestDTO, customerId);
			return ResponseEntity.ok(applayLoan);
			
		}

			

}
