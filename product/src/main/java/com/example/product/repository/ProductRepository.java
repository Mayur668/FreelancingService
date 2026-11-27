package com.example.product.repository;

import com.example.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface ProductRepository extends JpaRepository<Product,UUID>,JpaSpecificationExecutor<Product> {

    List<Product> findByNameContainingIgnoreCase(String name);
    Page<Product> findByPriceBetweenAndDeletedFalse(BigDecimal min,BigDecimal max,Pageable pageable);

    Optional<Product> findByIdAndDeletedFalse(UUID uuid);

    Page<Product> findByDeletedFalse(Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseAndDeletedFalse(String name,Pageable pageable);
}
