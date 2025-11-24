package com.example.BankSystem.controller;

import com.example.BankSystem.dto.*;
import com.example.BankSystem.model.Transaction;
import com.example.BankSystem.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Validated @RequestBody AccountRequest req){
        AccountResponse resp = accountService.createAccount(req);
        return new ResponseEntity<>(resp, HttpStatus.CREATED);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber){
        AccountResponse resp = accountService.getAccount(accountNumber);
        return ResponseEntity.ok(resp);
    }

    // ✅ Fixed getBalance mapping
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<Double> getBalance(@PathVariable String accountNumber) {
        Double balance = accountService.getBalance(accountNumber);
        return ResponseEntity.ok(balance);
    }

    @PutMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> updateAccount(@PathVariable String accountNumber, @Validated @RequestBody AccountRequest req){
        AccountResponse resp = accountService.updateAccount(accountNumber, req);
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountNumber){
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{accountNumber}/deposit")
    public ResponseEntity<Transaction> deposit(@PathVariable String accountNumber, @Validated @RequestBody AmountRequest req){
        Transaction txn = accountService.deposit(accountNumber, req);
        return ResponseEntity.ok(txn);
    }

    @PutMapping("/{accountNumber}/withdraw")
    public ResponseEntity<Transaction> withdraw(@PathVariable String accountNumber, @Validated @RequestBody AmountRequest req){
        Transaction txn = accountService.withdraw(accountNumber, req);
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@Validated @RequestBody TransferRequest req){
        Transaction txn = accountService.transfer(req);
        return ResponseEntity.ok(txn);
    }

    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String accountNumber){
        List<Transaction> txns = accountService.getTransactions(accountNumber);
        return ResponseEntity.ok(txns);
    }
}
