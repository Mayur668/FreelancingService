package com.example.demo.exception;


import com.example.demo.dto.ApiResponse;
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
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,HttpServletRequest request)
    {
        Map<String, String> errros= new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->errros.put(e.getField(),e.getDefaultMessage()));
        //using above line we are adding the data in the above map
        //Map<String, Object> response=new HashMap<>();
        //response.put("timestamp", LocalDateTime.now());
        //response.put("status",400);
        //response.put("errors",errros);

        ErrorResponse responseData=new ErrorResponse(404,"not found",ex.getMessage(),request.getRequestURI());
        return ResponseEntity.badRequest().body(responseData);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex,HttpServletRequest request)
    {
        ErrorResponse apiResponse=new ErrorResponse(500,"something went wrong",ex.getMessage(),request.getRequestURI());

        return new ResponseEntity<>(apiResponse,HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(ResourceNotFoundException ex,HttpServletRequest request)
    {
        /*Map<String,Object> error= new HashMap<>();
        error.put("timestamp",LocalDateTime.now());
        error.put("status",HttpStatus.NOT_FOUND.value());
        error.put("error",ex.getMessage());*/
        ErrorResponse response=new ErrorResponse(404,"", ex.getMessage(),request.getRequestURI());

        return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<String> handleOptimisticLock()
    {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Conflicts occured please try again");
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

