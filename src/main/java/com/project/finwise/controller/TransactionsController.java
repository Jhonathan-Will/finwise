package com.project.finwise.controller;

import com.project.finwise.dto.TransactionUpdateDTO;
import com.project.finwise.dto.TransactionsCreateDTO;
import com.project.finwise.model.TransactionsModel;
import com.project.finwise.service.CategoryService;
import com.project.finwise.service.PaymentMethodService;
import com.project.finwise.service.TransactionService;
import com.project.finwise.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transaction")
public class TransactionsController {

    @Autowired
    private TransactionService transactionService;
    @Autowired
    private PaymentMethodService paymentMethodService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<TransactionsModel> create(@RequestBody @Valid TransactionsCreateDTO dto ){
        return ResponseEntity.ok(this.transactionService.create(dto, this.userService.getUser(dto.id_user()).get(), this.categoryService.getCategory(dto.id_category()), this.paymentMethodService.getById(dto.id_paymentMethod())));
    }

    @GetMapping("")
    public ResponseEntity<List<TransactionsModel>> getAllByUser(@RequestParam(name = "id_user") Integer id_user){
        return ResponseEntity.ok(this.transactionService.getAllByUser(id_user));
    }

    @GetMapping("/")
    public ResponseEntity<TransactionsModel> getById(@RequestParam(name = "id") Integer id){
        return ResponseEntity.ok(this.transactionService.getById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<TransactionsModel> update(@RequestBody @Valid TransactionUpdateDTO dto) {
        return ResponseEntity.ok(this.transactionService.update(dto, this.categoryService.getCategory(dto.id_category()), this.paymentMethodService.getById(dto.id_paymentMethod())));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> delete(@RequestBody Integer id) {
        return ResponseEntity.ok(this.transactionService.delete(id) ? "Successfully to delete a transaction" : "Not possible to dele this transaction");
    }
}
