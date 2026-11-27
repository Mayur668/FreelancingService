package com.example.demo.controller;
import com.example.demo.dto.auth.UserResponse;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/internal/users")
public class UserInternalController {

    @Autowired
    UserService userService;

    @GetMapping("/{name}")
    public UserResponse findByUsername(@PathVariable String name)
    {
        return userService.findByUserName(name);
    }

    @GetMapping("{id}")
    public UserResponse getUserById(@PathVariable UUID id)
    {
        return userService.getUserById(id);
    }
}
