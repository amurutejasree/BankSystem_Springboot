package com.example.BankSystem.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TransferRequest {
    @NotBlank
    private String sourceAccount;
    @NotBlank
    private String destinationAccount;
    @DecimalMin(value = "0.01", inclusive = true)
    private Double amount;
}
