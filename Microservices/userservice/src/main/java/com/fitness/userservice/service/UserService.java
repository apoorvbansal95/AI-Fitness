package com.fitness.userservice.service;

import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.model.User;
import com.fitness.userservice.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserResponse register(@Valid RegisterRequest request) {

        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already exists");
        }
        User user= new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        //Saving in the DB//
        User savedUser=userRepository.save(user);    //.save method returns User Entity object

//***************************************************************************//

       //Returning response to User//
        UserResponse userResponse= new UserResponse();

        userResponse.setId(savedUser.getId());
        userResponse.setPassword(savedUser.getPassword());
        userResponse.setEmail(savedUser.getEmail());
        userResponse.setFirstName(savedUser.getFirstName());
        userResponse.setLastName(savedUser.getLastName());
        userResponse.setCreatedAt(savedUser.getCreatedAt());
        userResponse.setUpdatedAt(savedUser.getUpdatedAt());
        return userResponse;
        //***************************************************************************//
    }
//--------------------------------------------------------------------------------------------//
    public UserResponse getUserProfile(String userId) {
        User fetchedUser= userRepository.findById(userId)
                .orElseThrow(()-> new RuntimeException("User not found"));

        UserResponse userResponse= new UserResponse();
        userResponse.setId(fetchedUser.getId());
        userResponse.setPassword(fetchedUser.getPassword());
        userResponse.setEmail(fetchedUser.getEmail());
        userResponse.setFirstName(fetchedUser.getFirstName());
        userResponse.setLastName(fetchedUser.getLastName());
        userResponse.setCreatedAt(fetchedUser.getCreatedAt());
        userResponse.setUpdatedAt(fetchedUser.getUpdatedAt());
        return userResponse;
    }
    //--------------------------------------------------------------------------------------------//
    public Boolean existByUserId(String userId) {

        log.info("Calling USerValidation API with userID: {}", userId);
        return userRepository.existsById(userId);
    }
}
