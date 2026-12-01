package com.yeirel.stonesolutions.mappers;

import com.yeirel.stonesolutions.dto.material.MaterialRequest;
import com.yeirel.stonesolutions.dto.material.MaterialResponse;
import com.yeirel.stonesolutions.entidades.Material;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MaterialMapper {

    @Mapping(target = "id", ignore = true)
    Material toEntity(MaterialRequest materialRequest);

    MaterialResponse toResponse(Material material);

    @Mapping(target = "id", ignore = true)
    Material updateEntity(MaterialRequest request, @MappingTarget Material material);

    List<MaterialResponse> toResponseList(List<Material> materials);
}
