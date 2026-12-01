package com.banking.dto;

import java.math.BigDecimal;

import com.banking.enums.LoanType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateLoanRequestDTO {
	
	private BigDecimal loanAmount;
	
	private LoanType loanType;
	
	private Integer tenureMonths;
	
	private String purpose;

}
