package com.demo.upimesh.config;

import com.demo.upimesh.domain.entity.Account;
import com.demo.upimesh.repository.AccountRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired private AccountRepository accounts;

    @PostConstruct
    public void seedAccounts() {
        if (accounts.count() > 0) return;
        accounts.save(new Account("alice@demo", "Alice", new BigDecimal("5000.00")));
        accounts.save(new Account("bob@demo", "Bob", new BigDecimal("1000.00")));
        accounts.save(new Account("carol@demo", "Carol", new BigDecimal("2500.00")));
        accounts.save(new Account("dave@demo", "Dave", new BigDecimal("500.00")));
        log.info("Seeded 4 Payplus demo accounts");
    }
}
