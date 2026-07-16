package com.project.finwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.finwise.model.TransactionsModel;

public interface TransactionRepository extends JpaRepository<TransactionsModel, Integer>{
    
}
