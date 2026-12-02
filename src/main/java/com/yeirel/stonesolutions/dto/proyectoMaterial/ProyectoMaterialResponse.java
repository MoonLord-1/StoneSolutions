package com.yeirel.stonesolutions.dto.proyectoMaterial;

public record ProyectoMaterialResponse(
        Long id,
        Long materialId,
        String nombreMaterial,
        String unidad,
        int cantidadUsada
) {
}
