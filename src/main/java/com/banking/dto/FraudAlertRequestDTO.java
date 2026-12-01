package com.banking.dto;

import com.banking.enums.RiskLevel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudAlertRequestDTO {
	
	private String reason;
	
	private RiskLevel riskLevel;
	
	private Long transactionId;
	
	private Long customerId;

}
