package com.example.BankSystem.repo;

import com.example.BankSystem.model.Account;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface AccountRepo extends MongoRepository<Account, String> {
    Optional<Account> findByAccountNumber(String accountNumber);
    void deleteByAccountNumber(String accountNumber);
}

