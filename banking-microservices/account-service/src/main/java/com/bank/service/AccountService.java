package com.bank.service;

import com.bank.model.Account;
import com.bank.repo.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository repository;

    public Account create(Account account) {
        account.setActive(true);
        return repository.save(account);
    }

    public List<Account> getAllAccounts() {
        return repository.findAll();
    }


    public Account getByAccountNumber(String accNo) {
        return repository.findByAccountNumber(accNo)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public Account updateBalance(String accNo, double amount) {

        Account acc = getByAccountNumber(accNo);

        if (!acc.isActive()) {
            throw new RuntimeException("Account is inactive");
        }

        double newBalance = acc.getBalance() + amount;

        if (newBalance < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        acc.setBalance(newBalance);
        return repository.save(acc);
    }


    public Account changeStatus(String accNo, boolean status) {
        Account acc = getByAccountNumber(accNo);
        acc.setActive(status);
        return repository.save(acc);
    }

    public void deleteAccount(String accNo) {
        Account acc = getByAccountNumber(accNo);
        repository.delete(acc);
    }
}

