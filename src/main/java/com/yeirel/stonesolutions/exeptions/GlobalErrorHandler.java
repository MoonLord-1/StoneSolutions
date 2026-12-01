package com.yeirel.stonesolutions.exeptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;



@RestControllerAdvice
public class GlobalErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);
    @ExceptionHandler(ResourceNotFoundError.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public  MensajeError handleNotFoundException( ResourceNotFoundError ex){
        MensajeError resMsg = new MensajeError(ex.getMessage());
        return resMsg;
    }

    @ExceptionHandler(BadRequestError.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public  MensajeError handleBadRequestException( BadRequestError ex){
        MensajeError resMsg = new MensajeError(ex.getMessage());
        return resMsg;
    }

    @ExceptionHandler(ConflictError.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public  MensajeError handleConflictException( ConflictError ex){
        MensajeError resMsg = new MensajeError(ex.getMessage());
        return resMsg;
    }

}
