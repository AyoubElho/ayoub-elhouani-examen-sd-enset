package com.enset.virementservice.commonapi.exceptions;

public class InvalidVirementAmountException extends RuntimeException {
    public InvalidVirementAmountException(String message) {
        super(message);
    }
}
