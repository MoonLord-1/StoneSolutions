package com.yeirel.stonesolutions.mappers;

import com.yeirel.stonesolutions.dto.proyectoMaterial.ProyectoMaterialRequest;
import com.yeirel.stonesolutions.dto.proyectoMaterial.ProyectoMaterialResponse;
import com.yeirel.stonesolutions.entidades.ProyectoMaterial;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProyectoMaterialMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "proyecto", ignore = true)
    @Mapping(target = "material", ignore = true)
    ProyectoMaterial toEntity(ProyectoMaterialRequest request);

    @Mapping(target = "materialId", source = "material.id")
    @Mapping(target = "nombreMaterial", source = "material.nombre")
    @Mapping(target = "unidad", source = "material.unidad")
    ProyectoMaterialResponse toResponse(ProyectoMaterial proyectoMaterial);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "proyecto", ignore = true)
    @Mapping(target = "material", ignore = true)
    ProyectoMaterial updateEntity(ProyectoMaterialRequest request, @MappingTarget ProyectoMaterial proyectoMaterial);

    List<ProyectoMaterialResponse> toResponseList(List<ProyectoMaterial> proyectoMaterials);
}
