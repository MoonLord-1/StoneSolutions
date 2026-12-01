package com.yeirel.stonesolutions.service;

import com.yeirel.stonesolutions.dto.material.MaterialRequest;
import com.yeirel.stonesolutions.dto.material.MaterialResponse;
import com.yeirel.stonesolutions.entidades.Material;
import com.yeirel.stonesolutions.exceptions.ConflictException;
import com.yeirel.stonesolutions.exceptions.ResourceNotFoundException;
import com.yeirel.stonesolutions.mappers.MaterialMapper;
import com.yeirel.stonesolutions.repository.MaterialesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialesRepository materialesRepository;
    private final MaterialMapper materialMapper;


    @Transactional(readOnly = true)
    public List<MaterialResponse> obtenerTodosMateriales() {
        return materialMapper.toResponseList(materialesRepository.findAll());
    }

    @Transactional(readOnly = true)
    public MaterialResponse obtenerMaterialPorId(Long id) {
        Material material = buscarMaterial(id);
        return materialMapper.toResponse(material);
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> obtenerMaterialesPorStockBajo(){
        return materialMapper.toResponseList(materialesRepository.findConStockBajo());
    }

    private Material buscarMaterial(Long id) {
        return materialesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material no encontrado con el id " + id));
    }

    @Transactional
    public MaterialResponse guardarMaterial(MaterialRequest materialRequest) {

        if (materialesRepository.existsByNombreIgnoreCase(materialRequest.nombre().trim())) {
            throw new ConflictException("Ya existe un material con el nombre " + materialRequest.nombre());
        }
        return materialMapper.toResponse(materialesRepository.save(materialMapper.toEntity(materialRequest)));
    }

    @Transactional
    public MaterialResponse actualizarMaterial(MaterialRequest materialRequest, Long id) {
        Material material = buscarMaterial(id);
        if (!material.getNombre().equalsIgnoreCase(materialRequest.nombre().trim())) {
            if (materialesRepository.existsByNombreIgnoreCase(materialRequest.nombre().trim())) {
                throw new ConflictException("Ya existe un material con el nombre " + materialRequest.nombre());
            }
        }
        return materialMapper.toResponse(materialesRepository.save(materialMapper.updateEntity(materialRequest, material)));
    }

    @Transactional
    public void eliminarMaterial(Long id) {
        Material material = buscarMaterial(id);
        materialesRepository.delete(material);
    }


}
