package com.yeirel.stonesolutions.dto.proyecto;

import com.yeirel.stonesolutions.entidades.ProyectoEstado;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest (
        @NotNull(message = "El estado no debe ser nulo.")
        ProyectoEstado estado
){}
