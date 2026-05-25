package com.company.project.exception;

import org.springframework.http.HttpStatus;

public class InvalidOperationException extends ApiException {
    public InvalidOperationException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}