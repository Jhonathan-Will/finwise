package com.project.finwise.service;

import java.util.Optional;

import com.project.finwise.exception.DataMissingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.finwise.model.UserModel;
import com.project.finwise.repository.UserRepository;
import com.project.finwise.dto.UserCreateDTO;
import com.project.finwise.exception.ConflictDataException;
import com.project.finwise.exception.InvalidSearchParameterException;
import com.project.finwise.exception.ResourceNotFoundException;

/**
 * 
 * UserService is a class that provides business logic for user operations, it is responsible for handling user request and 
 * interacting with the UserRepository to perform CRUD operations on user data.
 * 
 * @author Jhonathan
 * @since 1.0
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * This method creates a new user base on the UserCreateDTO object that provides a name,
     * email and password. It first checks if the email already exists in the database.
     * @param data UserCreateDTO object containing the user data to be created
     * @return UserModel object representing the created user
     * @throws ConflictDataException if the email already exists in the database
     * @throws Exception if there is an error creating the user
     * @author Jhonathan   
     * @since 1.0
     */
    public UserModel createUser(UserCreateDTO data) throws Exception{
            if(userRepository.existsByEmail(data.email())){
                throw new ConflictDataException("Email already exists");
            }

            UserModel user = new UserModel();

            user.setName(data.name());
            user.setEmail(data.email());
            user.setPassword(passwordEncoder.encode(data.password()));

        try {
            return userRepository.save(user);
        } catch (Exception e) {
            throw new Exception("Error creating user: ");
        }
    }

    /**
     * This method return a Optional of UserModel based on the provided id.
     * @param id Integer representing the user ID to search for
     * @return Optional<UserModel> representing the possible user found
     * @throws ResourceNotFoundException if no user is found with the provided search parameter
     * @throws InvalidSearchParameterException if no search parameter is provided
     * @author Jhonathan
     * @since 1.0
     */
    public Optional<UserModel> getUser(Integer id) {
        if(id != null){
            Optional<UserModel> user = userRepository.findById(id);

            if(user.isEmpty()){
                throw new ResourceNotFoundException("Not found user with id: " + id);
            }

            return  user;
        }
        throw new InvalidSearchParameterException("At least one search parameter must be provide");
    }

    /**
     * This method return a UserModel contained the updated data provided
     * @param id Integer the direct the JPA to the original user for update
     * @param newData UserModel with the all data for update the user
     * @return object of the UserModel class contain the user with the new data
     * @throws ResourceNotFoundException if no user is found with the provided search parameter
     * @throws InvalidSearchParameterException if no search parameter is provided
     * @throws DataMissingException if the newData parameter is null
     * @author Jhonathan
     * @since 1.0
     */
    public UserModel updateUser(Integer id, UserModel newData) {

        if(this.getUser(id).isPresent()){
           if(newData != null){
               newData.setId(id);
               return userRepository.save(newData);
           }

           throw new DataMissingException("Disabled to update the user with null data");
       }

       throw new ResourceNotFoundException("Not found user with id: " + id);
    }

}
