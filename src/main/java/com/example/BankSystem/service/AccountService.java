package com.example.BankSystem.service;

import com.example.BankSystem.dto.AccountRequest;
import com.example.BankSystem.dto.AccountResponse;
import com.example.BankSystem.dto.AmountRequest;
import com.example.BankSystem.dto.TransferRequest;
import com.example.BankSystem.exception.AccountNotFoundException;
import com.example.BankSystem.exception.InsufficientBalanceException;
import com.example.BankSystem.exception.InvalidAmountException;
import com.example.BankSystem.model.Account;
import com.example.BankSystem.model.Transaction;
import com.example.BankSystem.repo.AccountRepo;
import com.example.BankSystem.repo.TransactionRepo;
import com.example.BankSystem.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepo accountRepository;
    private final TransactionRepo transactionRepository;
    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);
    public AccountResponse createAccount(AccountRequest req) {
        String accNo = IdGenerator.generateAccountNumber(req.getHolderName());
        Optional<Account> existing = accountRepository.findByAccountNumber(accNo);
        while(existing.isPresent()){
            accNo = IdGenerator.generateAccountNumber(req.getHolderName());
            existing = accountRepository.findByAccountNumber(accNo);
        }

        Account acc = Account.builder()
                .accountNumber(accNo)
                .holderName(req.getHolderName())
                .balance(req.getBalance() != null ? req.getBalance() : 0.0) // use request balance
                .status("ACTIVE")
                .createdAt(Instant.now()) // set creation time
                .transactionIds(new ArrayList<>())
                .build();

        Account saved = accountRepository.save(acc);
        logger.info("Created account {} for {}", saved.getAccountNumber(), saved.getHolderName());
        return mapToResponse(saved);
    }
    public Double getBalance(String accountNumber) {
        Account acc = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return acc.getBalance();
    }




    public AccountResponse getAccount(String accountNumber) {
        Account acc = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return mapToResponse(acc);
    }

    public AccountResponse updateAccount(String accountNumber, AccountRequest req) {
        Account acc = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        acc.setHolderName(req.getHolderName());
        Account saved = accountRepository.save(acc);
        return mapToResponse(saved);
    }

    public void deleteAccount(String accountNumber) {
        accountRepository.deleteByAccountNumber(accountNumber);
    }

    public List<Transaction> getTransactions(String accountNumber) {
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return transactionRepository.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }

    public Transaction deposit(String accountNumber, AmountRequest req) {
        if(req.getAmount() == null || req.getAmount() <= 0) throw new InvalidAmountException("Amount must be > 0");
        Account acc = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        acc.setBalance(acc.getBalance() + req.getAmount());
        accountRepository.save(acc);

        Transaction txn = Transaction.builder()
                .transactionId(IdGenerator.generateTransactionId())
                .type("DEPOSIT")
                .amount(req.getAmount())
                .status("SUCCESS")
                .destinationAccount(accountNumber)
                .build();
        Transaction savedTxn = transactionRepository.save(txn);
        acc.getTransactionIds().add(savedTxn.getTransactionId());
        accountRepository.save(acc);
        logger.info("Deposit {} to {}", req.getAmount(), accountNumber);
        return savedTxn;
    }

    public Transaction withdraw(String accountNumber, AmountRequest req) {
        if(req.getAmount() == null || req.getAmount() <= 0) throw new InvalidAmountException("Amount must be > 0");
        Account acc = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        if(acc.getBalance() < req.getAmount()) throw new InsufficientBalanceException("Insufficient balance");
        acc.setBalance(acc.getBalance() - req.getAmount());
        accountRepository.save(acc);

        Transaction txn = Transaction.builder()
                .transactionId(IdGenerator.generateTransactionId())
                .type("WITHDRAW")
                .amount(req.getAmount())
                .status("SUCCESS")
                .sourceAccount(accountNumber)
                .build();
        Transaction savedTxn = transactionRepository.save(txn);
        acc.getTransactionIds().add(savedTxn.getTransactionId());
        accountRepository.save(acc);
        logger.info("Withdraw {} from {}", req.getAmount(), accountNumber);
        return savedTxn;
    }

    @Transactional
    public Transaction transfer(TransferRequest req) {
        if(req.getAmount() == null || req.getAmount() <= 0) throw new InvalidAmountException("Amount must be > 0");
        if(req.getSourceAccount().equals(req.getDestinationAccount())) {
            throw new InvalidAmountException("source and destination must differ");
        }
        Account src = accountRepository.findByAccountNumber(req.getSourceAccount())
                .orElseThrow(() -> new AccountNotFoundException(req.getSourceAccount()));
        Account dst = accountRepository.findByAccountNumber(req.getDestinationAccount())
                .orElseThrow(() -> new AccountNotFoundException(req.getDestinationAccount()));
        if(src.getBalance() < req.getAmount()) throw new InsufficientBalanceException("Insufficient balance");

        src.setBalance(src.getBalance() - req.getAmount());
        dst.setBalance(dst.getBalance() + req.getAmount());
        accountRepository.save(src);
        accountRepository.save(dst);

        Transaction txn = Transaction.builder()
                .transactionId(IdGenerator.generateTransactionId())
                .type("TRANSFER")
                .amount(req.getAmount())
                .status("SUCCESS")
                .sourceAccount(req.getSourceAccount())
                .destinationAccount(req.getDestinationAccount())
                .build();
        Transaction savedTxn = transactionRepository.save(txn);
        src.getTransactionIds().add(savedTxn.getTransactionId());
        dst.getTransactionIds().add(savedTxn.getTransactionId());
        accountRepository.save(src);
        accountRepository.save(dst);
        logger.info("Transfer {} from {} to {}", req.getAmount(), req.getSourceAccount(), req.getDestinationAccount());
        return savedTxn;
    }

    private AccountResponse mapToResponse(Account acc){
        return AccountResponse.builder()
                .accountNumber(acc.getAccountNumber())
                .holderName(acc.getHolderName())
                .balance(acc.getBalance())
                .status(acc.getStatus())
                .createdAt(acc.getCreatedAt())
                .transactionIds(acc.getTransactionIds())
                .build();
    }
}
