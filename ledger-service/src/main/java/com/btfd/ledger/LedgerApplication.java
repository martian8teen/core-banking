package com.btfd.ledger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import com.btfd.common.ApiErrors;
@SpringBootApplication

@Import(ApiErrors.class)
public class LedgerApplication {
    public static void main(String[] args) { SpringApplication.run(LedgerApplication.class,args); }
}
