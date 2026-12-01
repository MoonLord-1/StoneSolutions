package com.yeirel.stonesolutions.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MensajeError(String message, Map<String, String> errores) {

    public MensajeError(String message) {
        this(message, null);
    }
}