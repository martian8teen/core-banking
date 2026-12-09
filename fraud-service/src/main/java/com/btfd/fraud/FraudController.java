package com.btfd.fraud;


import com.btfd.common.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/internal/fraud")
public class FraudController {
    private final RiskCache engine;
    private final String secret;
    public FraudController(RiskCache engine,@Value("${app.internal-secret}") String secret){this.engine=engine;this.secret=secret;}
    @PostMapping("/evaluate") public FraudResult evaluate(@RequestHeader("X-Internal-Secret") String credential,@Valid @RequestBody FraudRequest request){
        Secrets.require(credential,secret);return engine.evaluate(request);
    }
}
