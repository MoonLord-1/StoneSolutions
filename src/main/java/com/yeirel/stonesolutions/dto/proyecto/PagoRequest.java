package com.yeirel.stonesolutions.dto.proyecto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record PagoRequest(
        @NotNull(message = "No se puede envia vacio.")
        @Positive(message = "El monto pagado no puede ser negativo.")
        @Digits(integer = 10, fraction = 2,
                message = "El monto pagado admite hasta 10 enteros y 2 decimales.")
        BigDecimal monto
) {
}
