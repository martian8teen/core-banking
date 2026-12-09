package com.btfd.settlement;
import com.btfd.common.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/internal/settlement")
public class SettlementController {
    private final SettlementService service;private final String secret;
    public SettlementController(SettlementService service,@Value("${app.internal-secret}") String secret){this.service=service;this.secret=secret;}
    @PostMapping("/reserve") public SettlementService.Reservation reserve(@RequestHeader("X-Internal-Secret") String key,@Valid @RequestBody SettlementReservation request){Secrets.require(key,secret);return service.reserve(request);}
    @PostMapping("/{ref}/confirm") public SettlementService.Reservation confirm(@RequestHeader("X-Internal-Secret") String key,@PathVariable String ref){Secrets.require(key,secret);return service.finish(ref,true);}
    @PostMapping("/{ref}/cancel") public SettlementService.Reservation cancel(@RequestHeader("X-Internal-Secret") String key,@PathVariable String ref){Secrets.require(key,secret);return service.finish(ref,false);}
}
