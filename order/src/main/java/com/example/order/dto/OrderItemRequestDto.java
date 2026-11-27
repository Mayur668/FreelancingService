package com.example.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class OrderItemRequestDto {

    @NotNull(message="Product Id is required")
    private UUID productId;

    @Min(value=1,message="Quantity at least must be 1")
    private Integer quantity;
}
