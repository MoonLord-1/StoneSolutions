package com.yeirel.stonesolutions.dto.proyecto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


import java.math.BigDecimal;

public record PagoRequest(
        @NotNull(message = "No se puede enviar vacio.")
        @Positive(message = "El monto pagado debe ser mayor que 0.")
        @Digits(integer = 10, fraction = 2,
                message = "El monto pagado admite hasta 10 enteros y 2 decimales.")
        BigDecimal monto
) {
}
