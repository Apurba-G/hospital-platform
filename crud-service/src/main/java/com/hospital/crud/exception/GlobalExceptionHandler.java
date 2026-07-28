// src/main/java/com/hospital/crud/exception/GlobalExceptionHandler.java
package com.hospital.crud.exception;

import com.hospital.crud.dto.response.ApiResponse;
import com.hospital.crud.dto.response.ValidationErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<?> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return ApiResponse.fail("RESOURCE_NOT_FOUND", ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<?> handleConflict(ConflictException ex, HttpServletRequest req) {
        return ApiResponse.fail("CONFLICT", ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<?> handleDuplicate(DuplicateResourceException ex, HttpServletRequest req) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<?> handleOptimisticLock(HttpServletRequest req) {
        return ApiResponse.fail("OPTIMISTIC_LOCK_CONFLICT",
                "Record was updated by another request — please reload and retry",
                req.getRequestURI());
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiResponse<?> handleInvalidTransition(InvalidStatusTransitionException ex, HttpServletRequest req) {
        return ApiResponse.fail("INVALID_STATUS_TRANSITION", ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest req
    ) {
        List<ValidationErrorResponse.FieldError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> new ValidationErrorResponse.FieldError(
                        fe.getField(),
                        fe.getDefaultMessage(),
                        fe.getRejectedValue()
                ))
                .toList();
        return ValidationErrorResponse.of(req.getRequestURI(), errors);
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<?> handleBusiness(BusinessException ex, HttpServletRequest req) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(DatabaseException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<?> handleDatabase(DatabaseException ex, HttpServletRequest req) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<?> handleAll(Exception ex, HttpServletRequest req) {
        return ApiResponse.fail("INTERNAL_ERROR", "An unexpected error occurred: " + ex.getMessage(), req.getRequestURI());
    }
}