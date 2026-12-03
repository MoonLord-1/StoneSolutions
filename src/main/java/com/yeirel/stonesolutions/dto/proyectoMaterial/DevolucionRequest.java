package com.yeirel.stonesolutions.dto.proyectoMaterial;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DevolucionRequest(
        @NotNull(message = "La cantidad devuelta es obligatoria.")
        @Positive(message = "La cantidad devuelta debe ser mayor que cero.")
        Integer cantidadDevuelta
) {
}
