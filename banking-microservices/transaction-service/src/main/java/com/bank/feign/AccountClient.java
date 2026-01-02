package com.bank.feign;


import com.bank.config.FeignConfig;
import com.bank.model.Account;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = "account-service",configuration = FeignConfig.class)
public interface AccountClient {

    @PutMapping("/accounts/{accountNumber}/balance")
    Account updateBalance(
            @PathVariable("accountNumber") String accountNumber,
            @RequestParam("amount") double amount
    );
}

