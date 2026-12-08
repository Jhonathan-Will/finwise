package com.project.finwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.finwise.model.PaymentMethodModel;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethodModel, Integer> {

    boolean existsByPaymentIgnoreCase(String payment);
}
