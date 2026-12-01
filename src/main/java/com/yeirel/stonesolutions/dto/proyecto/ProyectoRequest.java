package com.yeirel.stonesolutions.dto.proyecto;

import com.yeirel.stonesolutions.entidades.ProyectoEstado;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProyectoRequest(
        @NotBlank(message = "No puede estar vacia la opcion.")
        @Size( max = 100)
        String nombre,

        @NotBlank(message = "No puede estar vacia la opcion.")
        @Size( max = 100)
        String cliente,

        @NotBlank(message = "No puede estar vacia la opcion.")
        @Size( max = 200)
        String direccion,
        @NotNull(message = "El precio es obligatorio.")
        @Positive(message = "El precio no puede ser negativo.")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales.")
        BigDecimal precioCobrar,

        @PositiveOrZero(message = "El precio no puede ser negativo.")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales.")
        BigDecimal montoPagado,

        @NotNull
        LocalDateTime fechaInicio,

        LocalDateTime fechaFin
) {

        public ProyectoRequest {
                nombre = nombre == null ? null : nombre.trim();
                cliente = cliente == null ? null : cliente.trim();
                direccion = direccion == null ? null : direccion.trim();
        }
}
