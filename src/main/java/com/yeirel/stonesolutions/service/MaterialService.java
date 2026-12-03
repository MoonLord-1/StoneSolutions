package com.yeirel.stonesolutions.service;

import com.yeirel.stonesolutions.dto.material.MaterialRequest;
import com.yeirel.stonesolutions.dto.material.MaterialResponse;
import com.yeirel.stonesolutions.entidades.Material;
import com.yeirel.stonesolutions.exceptions.BadRequestException;
import com.yeirel.stonesolutions.exceptions.ConflictException;
import com.yeirel.stonesolutions.exceptions.ResourceNotFoundException;
import com.yeirel.stonesolutions.mappers.MaterialMapper;
import com.yeirel.stonesolutions.repository.MaterialesRepository;
import com.yeirel.stonesolutions.repository.ProyectoMaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialesRepository materialesRepository;
    private final ProyectoMaterialRepository proyectoMaterialRepository;
    private final MaterialMapper materialMapper;


    @Transactional(readOnly = true)
    public List<MaterialResponse> obtenerTodosMateriales() {
        return materialMapper.toResponseList(materialesRepository.findAll());
    }

    @Transactional(readOnly = true)
    public MaterialResponse obtenerMaterialPorId(Long id) {
        return materialMapper.toResponse(buscarMaterial(id));
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> obtenerMaterialesPorStockBajo(){
        return materialMapper.toResponseList(materialesRepository.findConStockBajo());
    }

     Material buscarMaterial(Long id) {
        return materialesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material no encontrado con el id " + id));
    }

    @Transactional
    public MaterialResponse guardarMaterial(MaterialRequest materialRequest) {

        if (materialesRepository.existsByNombreIgnoreCase(materialRequest.nombre())) {
            throw new ConflictException("Ya existe un material con el nombre " + materialRequest.nombre());
        }
        return materialMapper.toResponse(materialesRepository.save(materialMapper.toEntity(materialRequest)));
    }

    @Transactional
    public MaterialResponse actualizarMaterial(Long id,MaterialRequest materialRequest) {
        Material material = buscarMaterial(id);
        if (!material.getNombre().equalsIgnoreCase(materialRequest.nombre())) {
            if (materialesRepository.existsByNombreIgnoreCase(materialRequest.nombre())) {
                throw new ConflictException("Ya existe un material con el nombre " + materialRequest.nombre());
            }
        }
        return materialMapper.toResponse(materialesRepository.save(materialMapper.updateEntity(materialRequest, material)));
    }

    public void descontarStock(Material material, int cantidadDescontada){

        if (material.getStockActual()<cantidadDescontada){
            throw new ConflictException("Stock insuficiente para descontar la cantidad solicitada.");
        }
        material.setStockActual(material.getStockActual()-cantidadDescontada);
        materialesRepository.save(material);
    }

    public void devolverMaterial(Material material, int cantidadDevuelta){
        if (cantidadDevuelta <= 0) {
            throw new BadRequestException("La cantidad a devolver debe ser mayor que cero.");
        }
        material.setStockActual(material.getStockActual()+cantidadDevuelta);
        materialesRepository.save(material);
    }

    @Transactional
    public void eliminarMaterial(Long id) {
        Material material = buscarMaterial(id);
        if(proyectoMaterialRepository.existsByMaterialId(id)){
            throw new ConflictException("El material con el id " + id + " está asignado a un proyecto, no se puede elimnar.");
        }
        materialesRepository.delete(material);
    }


}
