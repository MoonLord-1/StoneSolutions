package com.yeirel.stonesolutions.dto.proyectoMaterial;

import jakarta.validation.constraints.NotNull;

public record CancelarProyectoRequest(
        @NotNull(message = "Debe indicar si se devuelven los materiales.")
        Boolean devolverMateriales
) {
}
