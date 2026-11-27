package com.example.order.client;


import com.example.order.dto.ProductResponseDto;
import com.example.order.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name="USER-SERVICE",url="http://localhost:8081")
public interface UserClient {

        @GetMapping("/internal/users/{name}")
        UserResponse findByUsername(@PathVariable String name);

        @GetMapping("/internal/users/{id}")
        UserResponse getUserById(@PathVariable UUID id);

}
