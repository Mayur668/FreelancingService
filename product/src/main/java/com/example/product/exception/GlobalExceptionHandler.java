package com.example.product.exception;


import com.example.product.dto.ApiResponse;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleValidation(MethodArgumentNotValidException ex)
    {
        Map<String, String> errros= new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(e->errros.put(e.getField(),e.getDefaultMessage()));

        Map<String, Object> response=new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status",400);
        response.put("errors",errros);

        return ResponseEntity.badRequest().body(response);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneric(Exception ex)
    {
        /*Map<String,Object> response=new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status",HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("message",ex.getMessage());*/
        ApiResponse apiResponse=new ApiResponse(false,"something went wrong",null);

        return new ResponseEntity<>(apiResponse,HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFoundException(ResourceNotFoundException ex)
    {
        /*Map<String,Object> error= new HashMap<>();
        error.put("timestamp",LocalDateTime.now());
        error.put("status",HttpStatus.NOT_FOUND.value());
        error.put("error",ex.getMessage());*/

        ApiResponse<Object> response=new ApiResponse<>(false,ex.getMessage(),null);

        return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<String> handleOptimisticLock()
    {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Conflicts occured pleased try again");
    }

    @ExceptionHandler(InvalidCredentialException.class)
    public ResponseEntity<ErrorResponse> handleInvalidException(InvalidCredentialException ex, HttpServletRequest request)
    {
        ErrorResponse errorResponse=new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                ex.getMessage(),
                request.getRequestURI()
        );

        return new ResponseEntity<>(errorResponse,HttpStatus.UNAUTHORIZED);
    }

}

