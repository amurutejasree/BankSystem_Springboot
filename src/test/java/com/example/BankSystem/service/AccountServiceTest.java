package com.example.BankSystem.service;


import com.example.BankSystem.dto.AccountRequest;
import com.example.BankSystem.dto.AmountRequest;
import com.example.BankSystem.dto.TransferRequest;
import com.example.BankSystem.exception.InsufficientBalanceException;
import com.example.BankSystem.exception.InvalidAmountException;
import com.example.BankSystem.model.Account;
import com.example.BankSystem.model.Transaction;
import com.example.BankSystem.repo.AccountRepo;
import com.example.BankSystem.repo.TransactionRepo;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @Mock private AccountRepo accountRepository;
    @Mock private TransactionRepo transactionRepository;

    @InjectMocks private AccountService accountService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAccount_success() {
        AccountRequest req = new AccountRequest();
        req.setHolderName("John Doe");

        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.empty());
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        when(accountRepository.save(captor.capture())).thenAnswer(i -> {
            Account a = captor.getValue();
            a.setId(new ObjectId());
            return a;
        });

        var resp = accountService.createAccount(req);
        assertNotNull(resp.getAccountNumber());
        assertEquals("John Doe", resp.getHolderName());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void deposit_success() {
        String accNo = "JOH1001";
        Account acc = Account.builder().accountNumber(accNo).balance(100.0).build();
        when(accountRepository.findByAccountNumber(accNo)).thenReturn(Optional.of(acc));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));

        AmountRequest req = new AmountRequest();
        req.setAmount(50.0);
        Transaction txn = accountService.deposit(accNo, req);
        assertEquals(50.0, txn.getAmount());
        assertEquals("DEPOSIT", txn.getType());
        assertEquals(150.0, acc.getBalance());
    }

    @Test
    void withdraw_insufficientBalance() {
        String accNo = "JOH2002";
        Account acc = Account.builder().accountNumber(accNo).balance(30.0).build();
        when(accountRepository.findByAccountNumber(accNo)).thenReturn(Optional.of(acc));

        AmountRequest req = new AmountRequest();
        req.setAmount(50.0);

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(accNo, req));
    }

    @Test
    void withdraw_success() {
        String accNo = "JOH3003";
        Account acc = Account.builder().accountNumber(accNo).balance(200.0).build();
        when(accountRepository.findByAccountNumber(accNo)).thenReturn(Optional.of(acc));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));

        AmountRequest req = new AmountRequest();
        req.setAmount(100.0);
        Transaction txn = accountService.withdraw(accNo, req);
        assertEquals(100.0, txn.getAmount());
        assertEquals(100.0, acc.getBalance());
    }

    @Test
    void transfer_success() {
        String src = "SRC1234";
        String dst = "DST5678";
        Account aSrc = Account.builder().accountNumber(src).balance(500.0).build();
        Account aDst = Account.builder().accountNumber(dst).balance(100.0).build();

        when(accountRepository.findByAccountNumber(src)).thenReturn(Optional.of(aSrc));
        when(accountRepository.findByAccountNumber(dst)).thenReturn(Optional.of(aDst));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));

        TransferRequest req = new TransferRequest();
        req.setSourceAccount(src);
        req.setDestinationAccount(dst);
        req.setAmount(200.0);

        Transaction txn = accountService.transfer(req);
        assertEquals("TRANSFER", txn.getType());
        assertEquals(300.0, aSrc.getBalance());
        assertEquals(300.0, aDst.getBalance());
    }

    @Test
    void transfer_insufficientBalance() {
        String src = "SRC444";
        String dst = "DST444";
        Account aSrc = Account.builder().accountNumber(src).balance(50.0).build();
        Account aDst = Account.builder().accountNumber(dst).balance(0.0).build();

        when(accountRepository.findByAccountNumber(src)).thenReturn(Optional.of(aSrc));
        when(accountRepository.findByAccountNumber(dst)).thenReturn(Optional.of(aDst));

        TransferRequest req = new TransferRequest();
        req.setSourceAccount(src);
        req.setDestinationAccount(dst);
        req.setAmount(100.0);

        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(req));
    }

    @Test
    void deposit_invalidAmount() {
        assertThrows(InvalidAmountException.class, () -> {
            AmountRequest req = new AmountRequest();
            req.setAmount(0.0);
            accountService.deposit("ANY", req);
        });
    }
}
