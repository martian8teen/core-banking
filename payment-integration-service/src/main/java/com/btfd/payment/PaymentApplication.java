package com.btfd.payment;

import org.springframework.boot.SpringApplication;
 import org.springframework.boot.autoconfigure.SpringBootApplication;
 import org.springframework.context.annotation.Import;
 import com.btfd.common.ApiErrors;
 @SpringBootApplication
 @org.springframework.cloud.openfeign.EnableFeignClients
 @org.springframework.scheduling.annotation.EnableScheduling
 @Import(ApiErrors.class)
 public class PaymentApplication {
     public static void main(String[] args) { SpringApplication.run(PaymentApplication.class, args); }
 }
