package com.example.demo.service;

import com.example.demo.dto.auth.UserResponse;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    public UserResponse findByUserName(String userName)
    {
        UserEntity user=repository.findByUsername(userName).orElseThrow(()->new ResourceNotFoundException("user not found exception"));
        return mapToResponse(user);
    }

    public UserResponse mapToResponse(UserEntity user)
    {
        UserResponse userResponse=new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setUsername(user.getUsername());
        userResponse.setRole(user.getRole());
        return userResponse;
    }

    public UserResponse getUserById(UUID id)
    {
        UserEntity user=repository.findById(id).orElseThrow(()->new ResourceNotFoundException("user not found"));

        return mapToResponse(user);
    }


}
