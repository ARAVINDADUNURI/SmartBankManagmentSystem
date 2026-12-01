package com.banking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.enums.GoalStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SavingsRequestDTO {
	
	private String goalName;
	
	private BigDecimal targetedAmount;
	
	private BigDecimal currentAmount;
	
	private LocalDate targetedDate;
	
	private Long customerId;
	
	private GoalStatus goalStatus;

}
