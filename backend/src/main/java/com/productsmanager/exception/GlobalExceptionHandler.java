package com.productsmanager.exception;

import com.productsmanager.entity.dto.ErroDto;
import jakarta.xml.bind.ValidationException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroDto> handleValidationExceptions(MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();

        List<String> errorsMsg = result.getFieldErrors().stream().map(DefaultMessageSourceResolvable::getDefaultMessage).toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroDto(String.join(";", errorsMsg), HttpStatus.BAD_REQUEST.name()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErroDto> handleConflictException(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroDto(ex.getMessage(), HttpStatus.CONFLICT.name()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErroDto> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErroDto(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.name()));
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErroDto> handleNotFoundException(NoHandlerFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroDto(ex.getMessage(), HttpStatus.NOT_FOUND.name()));
    }

}