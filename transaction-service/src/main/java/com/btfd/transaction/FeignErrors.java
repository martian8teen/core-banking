package com.btfd.transaction;
import feign.FeignException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice
public class FeignErrors {
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String,String>> downstream(FeignException ex) {
        int code=ex.status();
        if(code>=400 && code<500) return ResponseEntity.status(code).body(Map.of("error","Banking service rejected the request ("+code+")"));
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error","Banking service unavailable; check status before retrying with the same reference"));
    }
}
