package com.bank.service;

import com.bank.feign.AccountClient;
import com.bank.feign.NotificationClient;
import com.bank.model.Transaction;
import com.bank.repo.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private AccountClient accountClient;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private TransactionService transactionService;

    // ---------------- STEP 3 ----------------
    @Test
    void deposit_shouldSucceed() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        Transaction result = transactionService.deposit("A1", 100);

        verify(accountClient).updateBalance("A1", 100);
        verify(notificationClient).send(anyString());
        assertEquals("DEPOSIT", result.getType());
    }

    // ---------------- STEP 4 ----------------
    @Test
    void deposit_shouldFail_whenAmountIsZero() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit("A1", 0));
    }

    // ---------------- STEP 5 ----------------
    @Test
    void transfer_shouldSucceed() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        Transaction tx = transactionService.transfer("A1", "A2", 50);

        verify(accountClient).updateBalance("A1", -50);
        verify(accountClient).updateBalance("A2", 50);
        verify(notificationClient).send(anyString());

        assertEquals("TRANSFER", tx.getType());
    }

    // ---------------- STEP 6 ----------------
    @Test
    void transfer_shouldFail_whenAccountServiceFails() {

        doThrow(new RuntimeException("Service down"))
                .when(accountClient)
                .updateBalance(anyString(), anyDouble());

        assertThrows(RuntimeException.class,
                () -> transactionService.transfer("A1", "A2", 100));
    }
}
