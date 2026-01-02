package com.bank.feign;

import com.bank.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "NOTIFICATION-SERVICE",configuration = FeignConfig.class)
public interface NotificationClient {

    @PostMapping("/api/notifications/send")
    void send(@RequestBody String message);
}

