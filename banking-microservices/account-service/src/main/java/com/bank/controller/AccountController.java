package com.bank.controller;

import com.bank.model.Account;
import com.bank.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Account account) {
        return ResponseEntity.ok(service.create(account));
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<Account>> getAll() {
        return ResponseEntity.ok(service.getAllAccounts());
    }

    // GET BY ACCOUNT NUMBER
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getByAccountNumber(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(service.getByAccountNumber(accountNumber));
    }

    // UPDATE BALANCE
    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<Account> updateBalance(
            @PathVariable String accountNumber,
            @RequestParam double amount) {

        return ResponseEntity.ok(service.updateBalance(accountNumber, amount));
    }

    // ACTIVATE / DEACTIVATE
    @PutMapping("/{accountNumber}/status")
    public ResponseEntity<Account> updateStatus(
            @PathVariable String accountNumber,
            @RequestParam boolean active) {

        return ResponseEntity.ok(service.changeStatus(accountNumber, active));
    }

    // DELETE
    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<String> delete(@PathVariable String accountNumber) {
        service.deleteAccount(accountNumber);
        return ResponseEntity.ok("Account deleted successfully");
    }
}
