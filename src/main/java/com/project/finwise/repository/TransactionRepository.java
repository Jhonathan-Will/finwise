package com.project.finwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.finwise.model.TransactionsModel;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionsModel, Integer>{
    List<TransactionsModel> findAllByUserId(Integer id_user);
}
