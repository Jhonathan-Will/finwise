package com.project.finwise.service;

import com.project.finwise.dto.CategoryCreateDTO;
import com.project.finwise.dto.CategoryUpdateDTO;
import com.project.finwise.exception.InternalException;
import com.project.finwise.exception.InvalidSearchParameterException;
import com.project.finwise.exception.ResourceNotFoundException;
import com.project.finwise.model.CategoryModel;
import com.project.finwise.model.UserModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.finwise.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Method responsible to create a category with the data provided by the CategoryCreateDTO
     * @param request is a record the brings the necessary data to create a category
     * @param user is a UserModel object that is used to relate to the new category
     * @return a CategoryModel that was successfully created
     */
    public CategoryModel create(CategoryCreateDTO request, UserModel user){
        CategoryModel category = new CategoryModel(request.name(), request.type(), user);

        return this.categoryRepository.save(category);
    }

    /**
     * Method responsible to find all categories of a user, can return empty list
     * @param id of the user that is used to search all categories
     * @return a list of CategoryModel or empty list when no data was already created
     * @throws InvalidSearchParameterException when the provided id_user is null
     * @throws InternalException when some unexpected happened
     */
    public List<CategoryModel> getAllByUser(Integer id){
        if(id != null){
            try {
                return this.categoryRepository.findAllByUser_Id(id);
            }  catch (Exception e ){
                throw new InternalException("Erro ao buscar categoria; " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
        throw new InvalidSearchParameterException("At least one search parameter must be provide");
    }

    public CategoryModel getCategory(Integer id){
        if(id != null){
            try {
                return this.categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Not possible to find a category with the provided id"));
            }  catch (Exception e ){
                throw new InternalException("Erro ao buscar categoria; " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
        throw new InvalidSearchParameterException("At least one search parameter must be provide");
    }

    /**
     * Method responsible to update a selected category with the provided data
     * @param dto is a record of CategoryUpdateDTO what brings the necessary to update a category
     * @return the updated category in a CategoryModel class
     * @throws ResourceNotFoundException when not exists a category with the id provided
     */
    public CategoryModel update(CategoryUpdateDTO dto){
        CategoryModel category = this.categoryRepository.findById(dto.id()).orElseThrow(() -> new ResourceNotFoundException("Not possible to find a category with id provided"));

        category.setName(dto.name());
        category.setType(dto.type());

        return this.categoryRepository.save(category);
    }

    /**
     * Method responsible to delete a category
     * @param id is the direct data to find and delete the selected category
     * @return nothing
     * @throws InternalException when some unexpected error happened
     */
    public boolean delete(Integer id){
        try {
            this.categoryRepository.deleteById(id);

            return true;
        }catch (Exception e) {
            throw new InternalException("Error to delete category -> " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
