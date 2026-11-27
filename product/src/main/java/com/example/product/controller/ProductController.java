package com.example.product.controller;
import com.example.product.dto.*;
//import com.example.product.entity.Order;
import com.example.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    @Autowired
    private ProductService productService;


    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponseDto>>> searchByName(@RequestParam String name,@RequestParam(defaultValue ="0") int page,@RequestParam(defaultValue="10") int pageSize)
    {
        PageResponse<ProductResponseDto> responseDto=productService.searchByName(name,page,pageSize);

        ApiResponse<PageResponse<ProductResponseDto>> apiResponse=new ApiResponse<>(true,"Product fetched successfully",responseDto);
        return new ResponseEntity(apiResponse, HttpStatus.OK);
    }


    @GetMapping("/filter/price")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponseDto>>> filterByPrice(@RequestParam BigDecimal minPrice, @RequestParam BigDecimal maxPrice,@RequestParam int page,@RequestParam int pageSize)
    {
        PageResponse<ProductResponseDto> responseDto= productService.filterByPrice(minPrice,maxPrice,page,pageSize);
        ApiResponse<PageResponse<ProductResponseDto>>apiResponse=new ApiResponse<>(true,"successfully found filtered data",responseDto);
        return new ResponseEntity<>(apiResponse,HttpStatus.OK);
    }


    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDto>> createProduct(@RequestBody ProductRequestDto dto)
    {
        System.out.println("entered in controller");
        ProductResponseDto responseDto=productService.createProduct(dto);
        ApiResponse<ProductResponseDto> response=new ApiResponse<>(true,"Product created successfully",responseDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED) ;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponseDto>>> getProudcts(@RequestParam(defaultValue = "0") int page,
                                                                                     @RequestParam(defaultValue = "10")int size,@RequestParam(defaultValue="createdAt") String sortBy,@RequestParam(defaultValue="desc") String direction)
    {
        PageResponse<ProductResponseDto> responseDto=productService.getProducts(page,size,sortBy,direction);
        ApiResponse<PageResponse<ProductResponseDto>> apiResponse=new ApiResponse<>(true,"successfully fetched products",responseDto);

        return new ResponseEntity<>(apiResponse,HttpStatus.OK);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> getProductById(@PathVariable UUID id)
    {
        ProductResponseDto responseDto= productService.getProductById(id);
        return ResponseEntity.ok(new ApiResponse<>(true,"Product fetched successfully",responseDto));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> updateProduct(@RequestBody ProductRequestDto product,@PathVariable UUID productId)
    {
        ProductResponseDto productResponseDto= productService.updateProduct(product,productId);
        ApiResponse<ProductResponseDto> responseDto=new ApiResponse<>(true,"updated successfully",productResponseDto);

        return new ResponseEntity(responseDto,HttpStatus.OK);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<String>> deleteById(@PathVariable UUID productId)
    {
        productService.deleteById(productId);

        return new ResponseEntity<>(new ApiResponse<>(true,"deleted successfully",""),HttpStatus.OK);
    }

}

