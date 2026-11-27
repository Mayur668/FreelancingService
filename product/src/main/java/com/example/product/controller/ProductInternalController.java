package com.example.product.controller;


import com.example.product.dto.ProductResponseDto;
import com.example.product.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/products")
public class ProductInternalController {

    private final ProductService productService;

    public ProductInternalController(ProductService productService)
    {
        this.productService=productService;
    }

    @GetMapping("/{id}")
    public ProductResponseDto getProductById(@PathVariable UUID id)
    {
        return productService.getProductById(id);
    }

}
