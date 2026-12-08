package com.project.finwise.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.finwise.model.CategoryModel;

public interface CategoryRepository extends JpaRepository<CategoryModel, Integer>{

    boolean existsByName(String name);

    Optional<CategoryModel> findByName(String name);

    List<CategoryModel> findAllByUser_Id(Integer id_user);
}
