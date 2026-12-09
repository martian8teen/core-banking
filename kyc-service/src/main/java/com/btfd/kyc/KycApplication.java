package com.btfd.kyc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import com.btfd.common.ApiErrors;
@SpringBootApplication
@org.springframework.cloud.openfeign.EnableFeignClients
@Import(ApiErrors.class)
public class KycApplication {
    public static void main(String[] args) { SpringApplication.run(KycApplication.class,args); }
}
