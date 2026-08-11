package com.example.DynamicPricingAPI.errorHandling;

public class DuplicateEmailException extends RuntimeException{

    public DuplicateEmailException(String message){
        super(message);
    }
}
