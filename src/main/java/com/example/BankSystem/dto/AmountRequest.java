package com.example.BankSystem.dto;


import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

@Data
public class AmountRequest {
    @DecimalMin(value = "0.01", inclusive = true, message = "amount must be > 0")
    private Double amount;
}
