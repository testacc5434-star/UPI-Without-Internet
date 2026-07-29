package com.demo.upimesh.repository;

import com.demo.upimesh.domain.entity.Account;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AccountRepository extends MongoRepository<Account, String> {
}
