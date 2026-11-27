package com.example.demo.exception;

public class BadRequestDemoException extends RuntimeException{

    public BadRequestDemoException(String message)
    {
        super(message);
    }
}
