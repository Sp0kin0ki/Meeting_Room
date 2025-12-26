package com.example.myProject.services;

import com.example.myProject.dto.UserRegistrationDto;
import com.example.myProject.entity.User;

public interface AuthService {
    void register(UserRegistrationDto registrationDTO);

    User getUser(String username);

    User getUserById(String id);
}
