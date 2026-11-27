package com.example.product.service;

import com.example.product.dto.PageResponse;
import com.example.product.dto.ProductRequestDto;
import com.example.product.dto.ProductResponseDto;
import com.example.product.entity.Product;
import com.example.product.exception.ResourceNotFoundException;
import com.example.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    @Autowired
    private final ProductRepository productRepository;

    @CacheEvict(value="products",allEntries = true)
    public ProductResponseDto createProduct(ProductRequestDto dto)
    {

        System.out.println("entered in service");
        Product entity= Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stockQuantity(dto.getStockQuantity())
                .active(true)
                .deleted(false)
                .build();
        Product saved=productRepository.save(entity);

        System.out.println("changing the response");
        return  mapToResponse(saved);

    }

    @Cacheable(value = "products")
    public PageResponse<ProductResponseDto> getProducts(int page,int size,String sortyBy,String direction)
    {
        Sort sort=direction.equalsIgnoreCase("asc")
                ?Sort.by(sortyBy).ascending():Sort.by(sortyBy).descending();

        Pageable pageable= PageRequest.of(page,size, sort);

        Page<ProductResponseDto> pageData= productRepository.findByDeletedFalse(pageable).map(this::mapToResponse);
        PageResponse<ProductResponseDto> pageResponse=wrapInside(pageData);
        return pageResponse;
    }

    private ProductResponseDto mapToResponse(Product entity)
    {
        ProductResponseDto dto=new ProductResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setPrice(entity.getPrice());
        dto.setStockQuantity(entity.getStockQuantity());
        return dto;
    }

    public PageResponse<ProductResponseDto> searchByName(String name,int page, int pageSize)
    {
        Pageable pageable=PageRequest.of(page,pageSize);
        Page<Product> pageData= productRepository.findByNameContainingIgnoreCaseAndDeletedFalse(name,pageable);
        Page<ProductResponseDto> responseDto=pageData
                .map(this::mapToResponse);
        PageResponse<ProductResponseDto> pageResponseDto=wrapInside(responseDto);
        return pageResponseDto;
    }

    public PageResponse<ProductResponseDto> filterByPrice(BigDecimal min, BigDecimal max,int page,int pageSize)
    {
        Pageable pageable=PageRequest.of(page,pageSize,Sort.by("createdAt").descending());
        Page<ProductResponseDto> pageResponse= productRepository.findByPriceBetweenAndDeletedFalse(min,max,pageable)
                .map(this::mapToResponse);

        PageResponse<ProductResponseDto> response=wrapInside(pageResponse);
        return response;
    }

    public ProductResponseDto getProductById(UUID id)
    {
        Optional<Product> product=productRepository.findByIdAndDeletedFalse(id);
        if(!product.isPresent())
        {
            throw new ResourceNotFoundException("product not found");
        }
        return mapToResponse(product.get());
    }


    @CacheEvict(value="products",allEntries = true)
    public ProductResponseDto updateProduct(ProductRequestDto product,UUID productId)
    {
        Product existingProduct =productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product not found"));

        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setUpdatedAt(LocalDateTime.now());

        productRepository.save(existingProduct);

        return mapToResponse(existingProduct);
    }

    @CacheEvict(value="products",allEntries = true)
    public void deleteById(UUID productId)
    {
        Product product= productRepository.findByIdAndDeletedFalse(productId).orElseThrow(()->new ResourceNotFoundException("product not found"));

        product.setDeleted(true);
        productRepository.save(product);
        // return "record deleted successfully";
    }

    public PageResponse<ProductResponseDto> wrapInside(Page<ProductResponseDto> t)
    {
        PageResponse<ProductResponseDto> responseDto=new PageResponse();
        responseDto.setContent(t.getContent());
        responseDto.setPage(t.getNumber());
        responseDto.setPageSize(t.getSize());
        responseDto.setTotalElements(t.getTotalElements());
        responseDto.setTotalPages(t.getTotalPages());
        return  responseDto;
    }
}
