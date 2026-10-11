package com.project.finwise.service;

import com.project.finwise.exception.ResourceNotFoundException;
import com.project.finwise.model.PaymentMethodModel;
import com.project.finwise.repository.PaymentMethodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentMethodService {

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    public List<PaymentMethodModel> getAll() {
        return this.paymentMethodRepository.findAll();
    }

    public PaymentMethodModel getById(Integer id) {
        return this.paymentMethodRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Not possible to find a payment method with the id provided"));
    }
}
