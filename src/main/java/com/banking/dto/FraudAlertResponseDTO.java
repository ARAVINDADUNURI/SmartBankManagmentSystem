package com.banking.dto;

import java.time.LocalDateTime;

import com.banking.enums.RiskLevel;
import com.banking.model.Customer;
import com.banking.model.Transactions;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudAlertResponseDTO {
	
	private Long alertId;
	
	private String reason;

	private RiskLevel riskLevel;
	
	private LocalDateTime detectedAt;
	
	private String adminRemarks;
	
	private LocalDateTime resolvedAt;
	
	private Long transactionId;
	
	private Long customerId;
	
	private String customerName;

}
