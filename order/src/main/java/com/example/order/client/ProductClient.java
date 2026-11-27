package com.example.order.client;

import com.example.order.dto.ProductResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name="PRODUCT-SERVICE")
public interface ProductClient {

    @GetMapping("/internal/products/{id}")
    ProductResponseDto getProductById(@PathVariable UUID id);
}