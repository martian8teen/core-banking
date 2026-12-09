package com.btfd.settlement;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.context.annotation.Import(com.btfd.common.ApiErrors.class)
public class SettlementApplication {
    public static void main(String[] args) { SpringApplication.run(SettlementApplication.class,args); }
}
