package com.bank.controller;

import com.bank.model.Transaction;
import com.bank.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/deposit")
    public Transaction deposit(
            @RequestParam String accountNumber,
            @RequestParam double amount) {

        return service.deposit(accountNumber, amount);
    }

    @PostMapping("/withdraw")
    public Transaction withdraw(
            @RequestParam String accountNumber,
            @RequestParam double amount) {

        return service.withdraw(accountNumber, amount);
    }

    @GetMapping
    public List<Transaction> getAllTransactions() {
        return service.getAllTransactions();
    }

    @GetMapping("/account/{accountNumber}")
    public List<Transaction> getByAccount(
            @PathVariable String accountNumber) {

        return service.getTransactionsByAccount(accountNumber);
    }
    @PostMapping("/transfer")
    public Transaction transfer(
            @RequestParam String fromAccount,
            @RequestParam String toAccount,
            @RequestParam double amount) {

        return service.transfer(fromAccount, toAccount, amount);
    }


}
