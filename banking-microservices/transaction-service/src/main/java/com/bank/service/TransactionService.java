package com.bank.service;

import com.bank.exception.InsufficientBalanceException;
import com.bank.feign.AccountClient;
import com.bank.feign.NotificationClient;
import com.bank.model.Transaction;
import com.bank.repo.TransactionRepository;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final AccountClient accountClient;
    private final NotificationClient notificationClient;
    private static final Logger log =
            LoggerFactory.getLogger(TransactionService.class);


    public TransactionService(TransactionRepository repository,
                              AccountClient accountClient,NotificationClient notificationClient) {
        this.repository = repository;
        this.accountClient = accountClient;
        this.notificationClient = notificationClient;
    }

    @CircuitBreaker(name = "accountService", fallbackMethod = "depositFallback")
    public Transaction deposit(String accountNumber, double amount) {

        log.info("Deposit started for account {}", accountNumber);

        if (amount <= 0) {
            log.warn("Invalid deposit amount {} for account {}", amount, accountNumber);

            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        log.info("Calling account service to update balance for account {}", accountNumber);
        accountClient.updateBalance(accountNumber, amount);

        Transaction tx = new Transaction();
        tx.setAccountNumber(accountNumber);
        tx.setAmount(amount);
        tx.setType("DEPOSIT");
        tx.setTimestamp(new Date());

        Transaction saved = repository.save(tx);
        log.info("Transaction completed successfully. TxId={}, Account={}",
                saved.getId(), accountNumber);

        // 🔔 notify
        notificationClient.send(
                "Deposit successful: ₹" + amount + " to account " + accountNumber
        );

        return saved;
    }

    @CircuitBreaker(name = "accountService", fallbackMethod = "withdrawFallback")
    public Transaction withdraw(String accountNumber, double amount) {

        log.info("Withdraw started for account {}", accountNumber);

        if (amount <= 0) {
            log.warn("Invalid withdraw amount {} for account {}", amount, accountNumber);
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        try {
            log.info("Calling account service to deduct balance for account {}", accountNumber);
            accountClient.updateBalance(accountNumber, -amount);
        } catch (FeignException.BadRequest ex) {
            log.error("Insufficient balance for account {}", accountNumber);
            throw new InsufficientBalanceException("Insufficient balance");
        }

        Transaction tx = new Transaction();
        tx.setAccountNumber(accountNumber);
        tx.setAmount(amount);
        tx.setType("WITHDRAW");
        tx.setTimestamp(new Date());

        Transaction saved = repository.save(tx);
        log.info("Withdraw completed successfully for account {}", accountNumber);

        notificationClient.send(
                "Withdrawal successful: ₹" + amount + " from account " + accountNumber
        );

        return saved;
    }

    @CircuitBreaker(name = "accountService", fallbackMethod = "transferFallback")
    public Transaction transfer(String fromAccount, String toAccount, double amount) {
        log.info("Transfer started: from={} to={}, amount={}", fromAccount, toAccount, amount);
        if (amount <= 0) {
            log.warn("Invalid transfer amount {}", amount);
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        try {
            log.info("Debiting account {}", fromAccount);
            accountClient.updateBalance(fromAccount, -amount);
            log.info("Crediting account {}", toAccount);
            accountClient.updateBalance(toAccount, amount);
        } catch (FeignException ex) {
            log.error("Transfer failed due to account service error", ex);
            throw new RuntimeException("Transfer failed due to account service error");
        }

        Transaction tx = new Transaction();
        tx.setAccountNumber(fromAccount);
        tx.setToAccount(toAccount);
        tx.setAmount(amount);
        tx.setType("TRANSFER");
        tx.setTimestamp(new Date());

        Transaction saved = repository.save(tx);
        log.info("Transfer completed successfully from {} to {}", fromAccount, toAccount);

        notificationClient.send(
                "Transfer successful: ₹" + amount +
                        " from " + fromAccount + " to " + toAccount
        );

        return saved;
    }



    // ---------------- FALLBACK METHODS ----------------

    public Transaction depositFallback(String accountNumber, double amount, Throwable ex) {
        Transaction tx = new Transaction();
        tx.setAccountNumber(accountNumber);
        tx.setAmount(amount);
        tx.setType("DEPOSIT_FAILED");
        tx.setTimestamp(new Date());
        return tx;
    }

    public Transaction withdrawFallback(String accountNumber, double amount, Throwable ex) {
        Transaction tx = new Transaction();
        tx.setAccountNumber(accountNumber);
        tx.setAmount(amount);
        tx.setType("WITHDRAW_FAILED");
        tx.setTimestamp(new Date());
        return tx;
    }

    public Transaction transferFallback(String from, String to, double amount, Throwable ex) {
        Transaction tx = new Transaction();
        tx.setAccountNumber(from);
        tx.setToAccount(to);
        tx.setAmount(amount);
        tx.setType("TRANSFER_FAILED");
        tx.setTimestamp(new Date());
        return tx;
    }



    // ---------------- QUERY METHODS ----------------

    public List<Transaction> getAllTransactions() {
        return repository.findAll();
    }

    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        return repository.findByAccountNumber(accountNumber);
    }
}



