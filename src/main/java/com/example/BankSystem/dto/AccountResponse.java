package com.example.BankSystem.dto;


import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Data
@Builder
public class AccountResponse {
    private String accountNumber;
    private String holderName;
    private Double balance;
    private String status;
    private Instant createdAt;

    private List<String> transactionIds;
}
