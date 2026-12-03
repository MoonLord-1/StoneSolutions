package com.yeirel.stonesolutions.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;


@RestControllerAdvice
public class GlobalErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public  MensajeError handleNotFoundException( ResourceNotFoundException ex){
        MensajeError resMsg = new MensajeError(ex.getMessage());
        return resMsg;
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public  MensajeError handleBadRequestException( BadRequestException ex){
        MensajeError resMsg = new MensajeError(ex.getMessage());
        return resMsg;
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public  MensajeError handleConflictException( ConflictException ex){
        MensajeError resMsg = new MensajeError(ex.getMessage());
        return resMsg;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public MensajeError handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.merge(error.getField(), error.getDefaultMessage(),
                        (anterior, nuevo) -> anterior + "; " + nuevo));

        return new MensajeError("Datos inválidos", errores);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public MensajeError handleDataIntegrityViolationException( DataIntegrityViolationException ex){
        log.warn("Violación de integridad de datos: {}", ex.getMessage());
        return new MensajeError("El registro está en uso o ya existe.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public MensajeError handleHttpMessageNotReadableException( HttpMessageNotReadableException ex){
        return new MensajeError("El cuerpo de la petición no es válido o está mal formado.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public MensajeError handleMethodArgumentTypeMismatchException( MethodArgumentTypeMismatchException ex){
        MensajeError resMsg = new MensajeError("El URL es invalido.");//ex.getMessage());
        return resMsg;
    }

}
