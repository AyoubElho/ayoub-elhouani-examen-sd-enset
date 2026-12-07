package com.enset.virementservice.commonapi.exceptions;

public class VirementNotFoundException extends RuntimeException {
    public VirementNotFoundException(String message) {
        super(message);
    }
}
