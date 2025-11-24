package com.example.BankSystem.model;


import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Document(collection = "transactions")
public class Transaction {
    @Id
    private ObjectId id;

    private String transactionId;
    private String type; // DEPOSIT/WITHDRAW/TRANSFER
    private Double amount;
    private Instant timestamp = Instant.now();
    private String status; // SUCCESS/FAILED
    private String sourceAccount; // nullable
    private String destinationAccount; // nullable
}
