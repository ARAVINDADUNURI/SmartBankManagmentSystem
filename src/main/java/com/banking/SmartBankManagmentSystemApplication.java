package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class SmartBankManagmentSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartBankManagmentSystemApplication.class, args);
    
	}

}
