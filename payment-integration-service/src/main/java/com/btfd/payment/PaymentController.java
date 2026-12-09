package com.btfd.payment;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/simulator")
public class PaymentController {
    private final PaymentSaga saga;private final PaymentAdapters adapters;private final String simulatorSecret;
    public PaymentController(PaymentSaga saga,PaymentAdapters adapters,@Value("${app.simulator-secret}") String simulatorSecret){this.saga=saga;this.adapters=adapters;this.simulatorSecret=simulatorSecret;}
    @PostMapping("/{channel}") public JsonNode pay(@RequestHeader("X-Simulator-Key") String key,@PathVariable PaymentChannel channel,@Valid @RequestBody SimulatorRequest request){Secrets.require(key,simulatorSecret);return saga.start(adapters.normalize(channel,request));}
    @GetMapping("/status/{ref}") public JsonNode status(@RequestHeader("X-Simulator-Key") String key,@PathVariable String ref){Secrets.require(key,simulatorSecret);return saga.status(ref);}
}
