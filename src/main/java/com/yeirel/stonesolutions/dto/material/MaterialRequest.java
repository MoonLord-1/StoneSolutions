package com.yeirel.stonesolutions.dto.material;

import jakarta.validation.constraints.*;
import org.springframework.security.core.parameters.P;

import java.math.BigDecimal;

public record MaterialRequest(
        @NotBlank(message = "No puede estar vacia la opcion.")
        @Size( max = 100)
        String nombre,
        @NotBlank(message = "No puede estar vacia la opcion.")
        @Size( max = 100)
        String unidad,
        @NotNull(message = "El precio es obligatorio.")
        @PositiveOrZero(message = "El precio no puede ser negativo.")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales.")
        BigDecimal precioUnitario,
        @NotNull
        @PositiveOrZero(message = "Los numeros deben ser positivos.")
        Integer stockActual,
        @NotNull
        @PositiveOrZero(message = "Los numeros deben ser positivos.")
        Integer stockMinimo) {

        public MaterialRequest {
                nombre = nombre == null ? null : nombre.trim();
                unidad = unidad == null ? null : unidad.trim();
        }
}
