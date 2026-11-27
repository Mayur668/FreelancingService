package com.example.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequestDto {

    @NotBlank(message="Product name is required")
    private String name;

    private String description;

    @NotNull(message="Price is required")
    @DecimalMin(value="0.0",inclusive = false,message="price should be greater than zero")
    private BigDecimal price;

    @NotNull(message="Stock is required")
    @Min(value=0,message="stock cannot be negative")
    private Integer stockQuantity;
}
