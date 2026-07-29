package com.demo.upimesh.repository;

import com.demo.upimesh.domain.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {
}
