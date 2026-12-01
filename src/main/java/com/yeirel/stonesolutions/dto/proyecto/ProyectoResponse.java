package com.yeirel.stonesolutions.dto.proyecto;

import com.yeirel.stonesolutions.entidades.EstadoDePago;
import com.yeirel.stonesolutions.entidades.ProyectoEstado;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProyectoResponse(
        Long id,
        String nombre,
        String cliente,
        String direccion,
        ProyectoEstado estado,
        BigDecimal costoEstimado,
        BigDecimal precioCobrar,
        BigDecimal montoPagado,
        EstadoDePago estadoPago,
        BigDecimal gananciaEstimada,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin) {
}
