package com.btfd.customer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.context.annotation.Import(com.btfd.common.ApiErrors.class)
public class CustomerApplication {
    public static void main(String[] args) { SpringApplication.run(CustomerApplication.class,args); }
}
