package com.example.book.exception;

import java.time.Instant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ControllerAdvice(basePackages = "com.example.book.controller.web")
public class WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(WebExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex,
                                 HttpServletRequest request,
                                 Model model) {
        populateErrorModel(
                model,
                HttpStatus.NOT_FOUND,
                "Book or Resource Not Found",
                ex.getMessage(),
                request
        );
        return "error/custom-error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDataIntegrity(DataIntegrityViolationException ex,
                                      HttpServletRequest request,
                                      Model model) {
        populateErrorModel(
                model,
                HttpStatus.CONFLICT,
                "Duplicate or Invalid Data",
                "Could not complete the request because of a database constraint (such as a duplicate ISBN).",
                request
        );
        return "error/custom-error";
    }

    @ExceptionHandler(jakarta.persistence.EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleEntityNotFound(jakarta.persistence.EntityNotFoundException ex,
                                       HttpServletRequest request,
                                       Model model) {
        populateErrorModel(
                model,
                HttpStatus.NOT_FOUND,
                "Entity Not Found",
                ex.getMessage(),
                request
        );
        return "error/custom-error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex,
                                   HttpServletRequest request,
                                   Model model) {
        log.error("Unexpected error at {}", request.getRequestURI(), ex);
        populateErrorModel(
                model,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something Went Wrong",
                "An unexpected error occurred while processing your request.",
                request
        );
        return "error/custom-error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(IllegalArgumentException ex,
                                       HttpServletRequest request,
                                       Model model) {
        populateErrorModel(model, HttpStatus.BAD_REQUEST, "Invalid Request", ex.getMessage(), request);
        return "error/custom-error";
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleIllegalState(IllegalStateException ex,
                                     HttpServletRequest request,
                                     Model model) {
        populateErrorModel(model, HttpStatus.CONFLICT, "Unable to Complete Request", ex.getMessage(), request);
        return "error/custom-error";
    }

    private void populateErrorModel(Model model,
                                    HttpStatus status,
                                    String errorTitle,
                                    String errorMessage,
                                    HttpServletRequest request) {
        model.addAttribute("statusCode", status.value());
        model.addAttribute("statusReason", status.getReasonPhrase());
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("path", request.getRequestURI());
        model.addAttribute("timestamp", Instant.now());
    }
}