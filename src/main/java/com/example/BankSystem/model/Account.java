package com.example.BankSystem.model;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "accounts")
public class Account {

    @Id
    private ObjectId id;  // Use ObjectId to match MongoDB

    private String accountNumber;
    private String holderName;
    private Double balance;
    private String status;

    // FIXED: use Instant for creation timestamp
    private Instant createdAt = Instant.now();

    @Builder.Default
    private List<String> transactionIds = new ArrayList<>();

    // Optional helper methods to work with id as String
    public String getIdString() {
        return id != null ? id.toHexString() : null;
    }

    public void setIdString(String id) {
        this.id = id != null ? new ObjectId(id) : null;
    }
}
