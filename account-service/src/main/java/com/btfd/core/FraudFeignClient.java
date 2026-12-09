package com.btfd.core;
import com.btfd.common.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="fraud-service")
public interface FraudFeignClient {
    @PostMapping("/internal/fraud/evaluate") FraudResult evaluate(@RequestHeader("X-Internal-Secret") String secret,@RequestBody FraudRequest request);
}
