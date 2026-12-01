package com.banking.dto;

import java.math.BigDecimal;

import com.banking.enums.TransactionType;
import com.banking.model.Account;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequestDTO {

    private Long senderAccountId;
    private Long receiverAccountId;
    private BigDecimal amount;
    private TransactionType transactionType;
    private String description;
}