package com.example.BankSystem.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AccountRequest {
    @NotBlank(message = "holderName must not be blank")
    private String holderName;
    private Double balance;
}
