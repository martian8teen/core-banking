package com.btfd.core;
import com.btfd.common.CustomerProfile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="customer-service")
public interface CustomerClient {
    @GetMapping("/internal/customers/{id}") CustomerProfile get(@RequestHeader("X-Internal-Secret") String key,@PathVariable("id") String id);
}
