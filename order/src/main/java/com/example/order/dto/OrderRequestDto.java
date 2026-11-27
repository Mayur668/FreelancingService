package com.example.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDto {
    // since we are using now Authentication Object
    //private UUID userId;

    @NotEmpty(message = "order must contain at least one item")
    @Valid
    private List<OrderItemRequestDto> items;
}
