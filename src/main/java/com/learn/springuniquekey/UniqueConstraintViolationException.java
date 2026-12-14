package com.learn.springuniquekey;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class UniqueConstraintViolationException extends ErrorResponseException {
    public UniqueConstraintViolationException(String message, Throwable cause) {
        super(HttpStatusCode.valueOf(409), ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, message, cause));
    }
}
