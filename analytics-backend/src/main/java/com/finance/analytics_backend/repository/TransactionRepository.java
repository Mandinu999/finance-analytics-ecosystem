package com.finance.analytics_backend.repository;

import com.finance.analytics_backend.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Spring Data JPA automatically provides basic CRUD operations here!
}