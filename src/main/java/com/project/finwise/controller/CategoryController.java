package com.project.finwise.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.finwise.dto.CategoryCreateDTO;
import com.project.finwise.model.CategoryModel;
import com.project.finwise.service.CategoryService;
import com.project.finwise.service.UserService;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<CategoryModel> create(CategoryCreateDTO request){
        return ResponseEntity.ok(this.categoryService.create(request, this.userService.getUser(request.id())));
    }

    @GetMapping("")
    public ResponseEntity<CategoryModel[]> getAll(int id_user){
        return ResponseEntity.ok(this.categoryService.getAllByUser(id_user));
    }
}
