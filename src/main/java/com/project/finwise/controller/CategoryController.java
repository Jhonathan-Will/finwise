package com.project.finwise.controller;

import com.project.finwise.dto.CategoryUpdateDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.project.finwise.dto.CategoryCreateDTO;
import com.project.finwise.model.CategoryModel;
import com.project.finwise.service.CategoryService;
import com.project.finwise.service.UserService;
import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<CategoryModel> create(@RequestBody CategoryCreateDTO request){
        return ResponseEntity.ok(this.categoryService.create(request, this.userService.getUser(request.id_user()).get()));
    }

    @GetMapping("")
    public ResponseEntity<List<CategoryModel>> getAll(@RequestParam(name = "id_user") Integer id_user){
        return ResponseEntity.ok(this.categoryService.getAllByUser(id_user));
    }

    @GetMapping("/")
    public ResponseEntity<CategoryModel> getById(@RequestParam(name = "id") Integer id) {
        return ResponseEntity.ok(this.categoryService.getCategory(id));
    }

    @PutMapping("/update")
    public ResponseEntity<CategoryModel> update(@RequestBody @Valid CategoryUpdateDTO request){
        return ResponseEntity.ok(this.categoryService.update(request));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> delete(@RequestBody Integer id){
        return ResponseEntity.ok(this.categoryService.delete(id) ? "Success to delete the category" : " Error to delete this category");
    }
}
