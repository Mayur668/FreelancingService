package com.example.order.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.example.order.enums.OrderStatus;
import com.example.order.security.Auditable;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="orders")
public class Order extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable=false,unique = true)
    private String orderNumber;

    //@ManyToOne
    //@JoinColumn(name="user_id")
    //private UserEntity user;

    //commenting to convert it into enumerated
    //private String status;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)// WHAT THEY DID TO THIS IN THE DATABASE
    private OrderStatus status;

    private BigDecimal totalAmount;

    private LocalDateTime createdAt=LocalDateTime.now();

    @JsonManagedReference
    @OneToMany(mappedBy ="order",cascade = CascadeType.ALL)
    private List<OrderItemEntity> items=new ArrayList<>();

}