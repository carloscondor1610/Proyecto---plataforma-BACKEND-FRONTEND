package com.company.project.exception;

import org.springframework.http.HttpStatus;

public class WorkflowExecutionException extends ApiException {
    public WorkflowExecutionException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}