package io.github.lunguion.uniquekey;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.util.List;

public class UniqueConstraintViolationException extends ErrorResponseException {

    private final List<String> fields;

    public UniqueConstraintViolationException(String message, List<String> fields) {
        super(HttpStatusCode.valueOf(409), ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, message), null);
        this.fields = List.copyOf(fields);
        getBody().setProperty("fields", this.fields);
    }

    public List<String> getFields() {
        return fields;
    }
}
