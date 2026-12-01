package com.yeirel.stonesolutions.mappers;

import com.yeirel.stonesolutions.dto.proyecto.ProyectoRequest;
import com.yeirel.stonesolutions.dto.proyecto.ProyectoResponse;
import com.yeirel.stonesolutions.entidades.Proyecto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProyectoMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "montoPagado", source = "montoPagado", defaultValue = "0")
    Proyecto toEntity(ProyectoRequest proyectoRequest);

    @Mapping(target = "estadoPago", expression = "java(proyecto.calcularEstadoPago())")
    ProyectoResponse toResponse(Proyecto proyecto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "montoPagado", ignore = true)
    Proyecto updateEntity(ProyectoRequest request, @MappingTarget Proyecto proyecto);

    List<ProyectoResponse> toResponseList(List<Proyecto> proyectos);

}
