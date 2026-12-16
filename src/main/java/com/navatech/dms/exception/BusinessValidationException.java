package com.navatech.dms.exception;

import lombok.Getter;

import java.util.Collections;
import java.util.List;

@Getter
public class BusinessValidationException extends RuntimeException {
    private final List<String> errors;

    public BusinessValidationException(String message) {
        super(message);
        this.errors = Collections.singletonList(message);
    }

    public BusinessValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = errors;
    }
}
