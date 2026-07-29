package com.demo.upimesh.repository;

import com.demo.upimesh.domain.entity.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findTop20ByOrderBySettledAtDesc();
    boolean existsByPacketHash(String packetHash);
}
