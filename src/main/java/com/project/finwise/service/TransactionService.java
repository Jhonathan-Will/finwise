package com.project.finwise.service;

import com.project.finwise.dto.TransactionUpdateDTO;
import com.project.finwise.dto.TransactionsCreateDTO;
import com.project.finwise.exception.InternalException;
import com.project.finwise.exception.InvalidSearchParameterException;
import com.project.finwise.exception.ResourceNotFoundException;
import com.project.finwise.model.CategoryModel;
import com.project.finwise.model.PaymentMethodModel;
import com.project.finwise.model.TransactionsModel;
import com.project.finwise.model.UserModel;
import com.project.finwise.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    public TransactionsModel create(TransactionsCreateDTO dto, UserModel user, CategoryModel category, PaymentMethodModel payment){
        try {
            return this.transactionRepository.save(new TransactionsModel(dto.description(), dto.amount(), dto.type(), dto.date(), user, category, payment));
        } catch (Exception e) {
            throw new InternalException("Unexpected error to create a Transaction : "+ e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    public List<TransactionsModel> getAllByUser(Integer id_user){
        if (id_user != null){
            try {
                return this.transactionRepository.findAllByUserId(id_user);
            }catch (Exception e){
                throw new InternalException("Unexpected error to get all transactions of the user : "+ e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }

        throw new InvalidSearchParameterException("At least the id have to be provided");
    }

    public TransactionsModel getById(Integer id){
        if (id != null){
            try {
                return this.transactionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Not possible to find a transaction with the id provided"));
            }catch (Exception e){
                throw new InternalException("Unexpected error to get all transactions of the user : "+ e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }

        throw new InvalidSearchParameterException("At least the id have to be provided");
    }

    public TransactionsModel update(TransactionUpdateDTO dto, CategoryModel category, PaymentMethodModel payment) {
        TransactionsModel transaction = this.transactionRepository.findById(dto.id()).orElseThrow(() -> new ResourceNotFoundException("Not possible to find a transaction with the provided id"));

        transaction.setDescription(dto.description());
        transaction.setAmount(dto.amount());
        transaction.setType(dto.type());
        transaction.setTransactionDate(dto.date());
        transaction.setPaymentMethod(payment);
        transaction.setCategory(category);

        try {
            return this.transactionRepository.save(transaction);
        }catch (Exception e) {
            throw new InternalException("Unexpected error to update a transaction : " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    public boolean delete(Integer id) {
        if(this.transactionRepository.existsById(id)){
            this.transactionRepository.deleteById(id);

            return true;
        }

        return false;
    }
}
