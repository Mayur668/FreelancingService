package com.example.order.controller;

import com.example.order.dto.ApiResponse;
import com.example.order.dto.OrderRequestDto;
import com.example.order.dto.OrderResponseDto;
import com.example.order.dto.PageResponse;
import com.example.order.enums.OrderStatus;
import com.example.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponseDto>> placeOrder(@Valid @RequestBody OrderRequestDto dto, Authentication authentication)
    {
        OrderResponseDto order= orderService.placeOrder(dto,authentication.getName());

        return new ResponseEntity<>(new ApiResponse<>(true,"order placed successfully",order), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('Admin') or @orderService.isOrderOwner(#orderId,authentication.name)")
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponseDto>> getOrderById(@PathVariable UUID orderId)
    {
        OrderResponseDto order= orderService.getOrderById(orderId);

        return new ResponseEntity<>(new ApiResponse<>(true,"order fetched successfully",order),HttpStatus.OK);

    }

   /* @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponseDto>>> getOrdersByUser(@PathVariable UUID userId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10")int pageSize)
    {
        PageResponse<OrderResponseDto> order= orderService.getOrderByUser(userId,page,pageSize);
        return new ResponseEntity<>(new ApiResponse<>(true,"order fetched successfully",order),HttpStatus.OK);

    }*/

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponseDto>>> geAllOrder(@RequestParam(defaultValue ="0") int page,@RequestParam(defaultValue = "10") int pageSize)
    {
        PageResponse<OrderResponseDto> order= orderService.getAllOrders(page,pageSize);
        return ResponseEntity.ok(new ApiResponse<>(true,"order fetched successfully",order));
    }

    @GetMapping("/myOrder")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponseDto>>> getAllUserOrder(Authentication authentication,@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int pageSize)
    {
        String userName=authentication.getName();
        System.out.println("userName"+userName);


        PageResponse<OrderResponseDto> response=new PageResponse<>();
        response=orderService.getAllUserOrder(userName,authentication,page,pageSize);
        return new ResponseEntity<>(new ApiResponse<>(true,"order fetched successfully",response),HttpStatus.OK);
    }

    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<OrderResponseDto>> updateOrderStatus(@PathVariable UUID orderId,@RequestParam OrderStatus status,Authentication authentication)
    {
        return new ResponseEntity<>(new ApiResponse<>(true,"updated successfully",orderService.updateOrderStatus(orderId,status,authentication.getName())),HttpStatus.OK);
    }

    @PostMapping("/cancelOrder/{id}")
    public ResponseEntity<ApiResponse<String>> cancelOrder(@PathVariable UUID id,@RequestParam String userName)
    {
         orderService.cancelOrder(id,userName);

         return new ResponseEntity<>( new ApiResponse<>(true,"order cancelled successfully",""),HttpStatus.OK);
    }

}