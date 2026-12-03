package com.yeirel.stonesolutions.service;

import com.yeirel.stonesolutions.dto.proyectoMaterial.ProyectoMaterialRequest;
import com.yeirel.stonesolutions.dto.proyectoMaterial.ProyectoMaterialResponse;
import com.yeirel.stonesolutions.entidades.Material;
import com.yeirel.stonesolutions.entidades.Proyecto;
import com.yeirel.stonesolutions.entidades.ProyectoMaterial;
import com.yeirel.stonesolutions.exceptions.ConflictException;
import com.yeirel.stonesolutions.exceptions.ResourceNotFoundException;
import com.yeirel.stonesolutions.mappers.ProyectoMaterialMapper;
import com.yeirel.stonesolutions.repository.ProyectoMaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProyectoMaterialService {

    private final ProyectoMaterialRepository proyectoMaterialRepository;
    private final ProyectoService proyectoService;
    private final MaterialService materialService;

    private final ProyectoMaterialMapper proyectoMaterialMapper;

    @Transactional(readOnly = true)
    public List<ProyectoMaterialResponse> obtenerMaterialesPorProyecto(Long id){
        return proyectoMaterialMapper.toResponseList(proyectoMaterialRepository.findByProyectoId(id));
    }

    public boolean existsByMaterialId(Long materialId) {
        return proyectoMaterialRepository.existsByMaterialId(materialId);
    }

    ProyectoMaterial obtenerProyectoMaterial(Long id){
        return proyectoMaterialRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Proyecto material no encontrado"));
    }
    @Transactional
    public ProyectoMaterialResponse añadirProyectoMaterial(ProyectoMaterialRequest request){
        Proyecto proyecto= proyectoService.obtenerProyecto(request.idProyecto());
        Material material = materialService.buscarMaterial(request.idMaterial());

        if (proyectoMaterialRepository.existsByProyectoIdAndMaterialId(request.idProyecto(), request.idMaterial())) {
            throw new ConflictException("Este material ya está asignado al proyecto.");
        }
        if (!proyectoMaterialRepository.existsByProyectoId(request.idProyecto())){
           proyectoService.iniciarProyecto(proyecto);
        }
        materialService.descontarStock(material,request.cantidadUsada());

        ProyectoMaterial nuevoRegistro = proyectoMaterialMapper.toEntity(request);
        nuevoRegistro.setProyecto(proyecto);
        nuevoRegistro.setMaterial(material);

        return proyectoMaterialMapper.toResponse(proyectoMaterialRepository.save(nuevoRegistro));
    }

    @Transactional
    public void eliminarProyectoMaterial(Long id){
        ProyectoMaterial proyectoMaterial = obtenerProyectoMaterial(id);
        proyectoMaterialRepository.deleteById(id);
    }




}
