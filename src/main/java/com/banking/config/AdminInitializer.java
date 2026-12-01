package com.banking.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.banking.dao.CustomerRepository;
import com.banking.enums.Role;
import com.banking.model.Customer;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner createAdmin(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String adminEmail = "admin@smartbank.com";

            if (customerRepository.findByEmail(adminEmail).isEmpty()) {

                Customer admin = new Customer();

                admin.setFirstName("System");
                admin.setLastName("Admin");
                admin.setEmail(adminEmail);
                admin.setPassword(
                    passwordEncoder.encode("Admin@123")
                );
                admin.setRole(Role.ADMIN);

                customerRepository.save(admin);

                System.out.println("ADMIN CREATED SUCCESSFULLY");
            }
        };
    }
}

