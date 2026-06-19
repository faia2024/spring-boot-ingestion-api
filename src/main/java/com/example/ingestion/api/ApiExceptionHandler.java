package com.example.ingestion.api;

import com.example.ingestion.service.EventNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Converts expected API failures into consistent RFC 9457 problem responses.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Returns field-level validation details when request-body constraints fail.
     *
     * @param exception validation exception raised by Spring MVC
     * @return a 400 problem response containing the invalid field messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setTitle("Invalid request");
        problem.setType(URI.create("https://example.com/problems/validation-error"));
        problem.setProperty("errors", errors);
        return problem;
    }

    /**
     * Returns a 404 problem when an event ID is not present in transient storage.
     *
     * @param exception missing-event exception raised by the service
     * @return a not-found problem response
     */
    @ExceptionHandler(EventNotFoundException.class)
    public ProblemDetail handleNotFound(EventNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Event not found");
        problem.setType(URI.create("https://example.com/problems/event-not-found"));
        return problem;
    }

    /**
     * Treats malformed UUID path values as a client error rather than an internal error.
     *
     * @param exception type-conversion exception raised by Spring MVC
     * @param request incoming servlet request, used to identify the invalid parameter
     * @return a bad-request problem response
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Path parameter '%s' must be a valid UUID".formatted(exception.getName()));
        problem.setTitle("Invalid request");
        problem.setType(URI.create("https://example.com/problems/invalid-parameter"));
        problem.setProperty("path", request.getRequestURI());
        return problem;
    }
}
