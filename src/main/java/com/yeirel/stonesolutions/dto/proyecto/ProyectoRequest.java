package com.yeirel.stonesolutions.dto.proyecto;

import com.yeirel.stonesolutions.entidades.ProyectoEstado;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProyectoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100)
        String nombre,

        @NotBlank(message = "El cliente es obligatorio.")
        @Size(max = 100)
        String cliente,

        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 200)
        String direccion,

        @NotNull(message = "El precio a cobrar es obligatorio.")
        @Positive(message = "El precio a cobrar debe ser mayor que cero.")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales.")
        BigDecimal precioCobrar,

        @PositiveOrZero(message = "El monto pagado no puede ser negativo.")
        @Digits(integer = 10, fraction = 2,
                message = "El monto pagado admite hasta 10 enteros y 2 decimales.")
        BigDecimal montoPagado,

        @NotNull(message = "La fecha de inicio es obligatoria.")
        LocalDateTime fechaInicio,

        LocalDateTime fechaFin
) {

        public ProyectoRequest {
                nombre = nombre == null ? null : nombre.trim();
                cliente = cliente == null ? null : cliente.trim();
                direccion = direccion == null ? null : direccion.trim();
        }
}
