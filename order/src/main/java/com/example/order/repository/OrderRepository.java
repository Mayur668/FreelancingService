package com.example.order.repository;

import com.example.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    //Page<Order> findByUser_Id(UUID userId, Pageable pageable);

    //List<Order> findByUser(UserEntity user);
    Page<Order>findByUserId(UUID user,Pageable pageable);

}
