package com.knk.RozarPayDummy.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

@RestControllerAdvice
public class ErrorHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> business(ApiException e){
        return ResponseEntity.status(e.status).body(Map.of("message",e.getMessage()));
    }
    //method ke  argument ke exception ko handle krta h
    @ExceptionHandler({MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingRequestHeaderException.class

    })

    ResponseEntity<?> validation(Exception e){
        String mess=e instanceof MethodArgumentNotValidException v
                ?v.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).
                findFirst().orElse("Invalid request"):"invalid request,missing header ,unkniwn field";
        return ResponseEntity.badRequest().body(Map.of("message",mess));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> duplicate(DataIntegrityViolationException e){
        return ResponseEntity.status(409).body(Map.of("message","dublicate or conflict record"));
    }
}
