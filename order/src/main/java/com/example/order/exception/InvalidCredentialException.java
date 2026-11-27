package com.example.order.exception;

public class InvalidCredentialException extends RuntimeException{

    public InvalidCredentialException(String message)
    {
        super(message);
    }
}
