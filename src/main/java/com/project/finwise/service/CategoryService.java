package com.project.finwise.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.finwise.repository.CategoryRepository;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public CategoryModel create(CategoryCreateDTO request, UserModel user){
        CategoryModel category = new CategoryModel(request.name(), request.type(), user);

        return this.categoryRepository.save(category);
    }

    public CategoryModel[] getAllByUser(int id){
        if(id != null){
            this.categoryRepository.find
        }
    }
}
