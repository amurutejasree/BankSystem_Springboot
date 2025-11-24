package com.example.BankSystem.repo;


import com.example.BankSystem.model.Transaction;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRepo extends MongoRepository<Transaction, ObjectId> {
    List<Transaction> findBySourceAccountOrDestinationAccount(String source, String destination);
}
