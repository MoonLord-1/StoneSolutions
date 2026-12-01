package com.yeirel.stonesolutions.dto.material;

import java.math.BigDecimal;

public record MaterialResponse(
        Long id,
        String nombre,
        String unidad,
        BigDecimal precioUnitario,
        int stockActual,
        int stockMinimo) {
}
