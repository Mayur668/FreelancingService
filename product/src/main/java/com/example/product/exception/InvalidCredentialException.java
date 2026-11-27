package com.example.product.exception;

public class InvalidCredentialException extends RuntimeException{

    public InvalidCredentialException(String message)
    {
        super(message);
    }
}
