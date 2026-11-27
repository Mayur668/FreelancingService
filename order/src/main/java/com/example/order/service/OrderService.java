package com.example.order.service;
import com.example.order.client.ProductClient;
import com.example.order.client.UserClient;
import com.example.order.dto.*;
import com.example.order.entity.Order;
import com.example.order.entity.OrderItemEntity;
import com.example.order.enums.OrderStatus;
import com.example.order.exception.ResourceNotFoundException;
import com.example.order.repository.OrderItemRepository;
import com.example.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    /*private final ProductRepository productRepository;
    private final UserRepository userRepository;*/
    private final ProductClient productClient;
    private final UserClient userClient;
    
    @Transactional
    public OrderResponseDto placeOrder(OrderRequestDto dto,String userName)
    {
       // UserEntity user=userRepository.findByUsername(userName).orElseThrow(()->new ResourceNotFoundException("user not found"));
         UserResponse user=userClient.findByUsername(userName);


        Order order= Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .userId(user.getId())
                .status(OrderStatus.CREATED)
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal totalAmount=BigDecimal.ZERO;

        for(OrderItemRequestDto itemDto:dto.getItems())
        {
            //Product product=productRepository.findById(itemDto.getProductId()).orElseThrow(()->new ResourceNotFoundException("Product not found"));
            ProductResponseDto product=getProduct(itemDto.getProductId());

            if(product.getStockQuantity()<itemDto.getQuantity())
            {
                throw new ResourceNotFoundException("insuffiecient stock for product");
            }
            product.setStockQuantity(product.getStockQuantity()- itemDto.getQuantity());

            BigDecimal itemTotal=product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            totalAmount=totalAmount.add(itemTotal);
            OrderItemEntity orderItem=OrderItemEntity.builder()
                    .order(order)
                    .productId(itemDto.getProductId())
                    .quantity(itemDto.getQuantity())
                    .price(product.getPrice())
                    .build();

                order.getItems().add(orderItem);
        }
        order.setTotalAmount(totalAmount);

        Order orderData= orderRepository.save(order);
        return mapToResponse(orderData);

    }

    public OrderResponseDto getOrderById(UUID id)
    {
        Order order=orderRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("order not found"));

        return mapToResponse(order);
    }

    public PageResponse<OrderResponseDto> getOrderByUser(UUID userId,int page,int pageSize)
    {
        Pageable pageable= PageRequest.of(page,pageSize, Sort.by("createdAt").descending());
        Page<OrderResponseDto> orderData= orderRepository.findByUserId(userId,pageable).map(this::mapToResponse);

        PageResponse<OrderResponseDto> orderResponseDto=wrapInside(orderData);
        return orderResponseDto;
    }

    public PageResponse<OrderResponseDto> getAllOrders(int page,int pageSize)
    {
        Pageable pageable=PageRequest.of(page,pageSize,Sort.by("createdAt").descending());
        Page<OrderResponseDto> responseDto= orderRepository.findAll(pageable).map(this::mapToResponse);
        PageResponse<OrderResponseDto> pageResponse=wrapInside(responseDto);
        return pageResponse;
    }

    public PageResponse<OrderResponseDto> getAllUserOrder(String userName, Authentication authentication,int page,int pageSize)
    {
        PageResponse<OrderResponseDto> responseDto=new PageResponse<>();
        Page<OrderResponseDto> orderResponseDto;
        List<OrderResponseDto> response=new ArrayList<>();
        Pageable pageable=PageRequest.of(page,pageSize,Sort.by("createdAt").descending());
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("Role_Admin"))) {

            orderResponseDto= orderRepository.findAll(pageable).map(this::mapToResponse);
        }
        else{

            System.out.println("in else part");
            UserResponse user=userClient.findByUsername(userName);
            orderResponseDto=orderRepository.findByUserId(user.getId(),pageable).map(this::mapToResponse);

        }
         responseDto=wrapInside(orderResponseDto);
        return responseDto;
    }

    @Transactional
    public OrderResponseDto updateOrderStatus(UUID orderId,OrderStatus status,String userName)
    {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new ResourceNotFoundException("Order not found"));

        UserResponse userResponse=new UserResponse();
        userResponse=userClient.getUserById(order.getId());

        if(!userResponse.getUsername().equals(userName))
        {
            throw new ResourceNotFoundException("User cannot update someone else order");
        }
        order.setStatus(status);
        return mapToResponse(order);
    }

    @Transactional
    public void cancelOrder(UUID orderId,String userName)
    {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new ResourceNotFoundException("order not found"));

        UserResponse response=userClient.getUserById(order.getUserId());
        if(!response.getUsername().equals(userName))
        {
            throw new ResourceNotFoundException("user cannot cancel someone else order");
        }

        if(order.getStatus()==OrderStatus.SHIPPED || order.getStatus()==OrderStatus.DELIVERED)
        {
            throw new ResourceNotFoundException("Order cannot be cancelled now");
        }

        for(OrderItemEntity item:order.getItems())
        {
            ProductResponseDto product=getProduct(item.getProductId());
            product.setStockQuantity(product.getStockQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
    }

    private OrderResponseDto mapToDto(Order order)
    {
        OrderResponseDto dto=new OrderResponseDto();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setStatus(order.getStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }

    public boolean isOrderOwnership(UUID orderId,String userName)
    {
        Order order= orderRepository.findById(orderId).orElseThrow(()->new ResourceNotFoundException("ourder not found"));

        UserResponse response=userClient.getUserById(order.getUserId());
        if (response.getUsername().equals(userName))
        {
            return true;
        }
        else{
            return false;
        }

    }

    private OrderResponseDto mapToResponse(Order entity)
    {
        OrderResponseDto dto=new OrderResponseDto();
        dto.setId(entity.getId());
        dto.setOrderNumber(entity.getOrderNumber());
        dto.setStatus(entity.getStatus());
        dto.setTotalAmount(entity.getTotalAmount());
        return dto;

    }

    public PageResponse<OrderResponseDto> wrapInside(Page<OrderResponseDto> t)
    {
        PageResponse<OrderResponseDto> responseDto=new PageResponse();
        responseDto.setContent(t.getContent());
        responseDto.setPage(t.getNumber());
        responseDto.setPageSize(t.getSize());
        responseDto.setTotalElements(t.getTotalElements());
        responseDto.setTotalPages(t.getTotalPages());
        return  responseDto;
    }

    @Retry(name ="PRODUCT-SERVICE",fallbackMethod ="productFallback")
    @CircuitBreaker(name="PRODUCT-SERVICE",fallbackMethod="productFallback")
    public ProductResponseDto getProduct(UUID productId)
    {
        return productClient.getProductById(productId);
    }

    public ProductResponseDto productFallback(UUID productId,Exception ex)
    {
        System.out.println("Fallback triggered: "+ex.getMessage());

        ProductResponseDto fallback=new ProductResponseDto();
        fallback.setId(productId);
        fallback.setName("Product not avaialble");
        fallback.setPrice(new BigDecimal(0.0));
        return fallback;
    }

}