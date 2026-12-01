package com.yeirel.stonesolutions.service;

import com.yeirel.stonesolutions.dto.proyecto.ProyectoRequest;
import com.yeirel.stonesolutions.dto.proyecto.ProyectoResponse;
import com.yeirel.stonesolutions.entidades.Proyecto;
import com.yeirel.stonesolutions.entidades.ProyectoEstado;
import com.yeirel.stonesolutions.exceptions.BadRequestException;
import com.yeirel.stonesolutions.exceptions.ConflictException;
import com.yeirel.stonesolutions.exceptions.ResourceNotFoundException;
import com.yeirel.stonesolutions.mappers.ProyectoMapper;
import com.yeirel.stonesolutions.repository.ProyectosRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProyectoService {
    private final ProyectosRepository proyectosRepository;
    private final ProyectoMapper proyectoMapper;


    private Proyecto obtenerProyecto(Long idProyecto) {
        return proyectosRepository.findById(idProyecto)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado con el id: " + idProyecto));
    }

    @Transactional(readOnly = true)
    public ProyectoResponse obtenerProyectoPorId(Long idProyecto) {
        return proyectoMapper.toResponse(obtenerProyecto(idProyecto));
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponse> obtenerProyectos() {
        return proyectoMapper.toResponseList(proyectosRepository.findAll());
    }

    @Transactional
    public ProyectoResponse crearProyecto(ProyectoRequest proyectoRequest) {
        if (proyectoRequest.fechaFin() != null) {
            if (proyectoRequest.fechaFin().isBefore(proyectoRequest.fechaInicio()) ||
                    proyectoRequest.fechaFin().isEqual(proyectoRequest.fechaInicio())){
                throw new BadRequestException("La fecha de fin debe ser posterior a la de inicio.");
            }
        }
        if (proyectosRepository.existsByNombreIgnoreCase(proyectoRequest.nombre())) {
            throw new ConflictException("Ya existe un proyecto con el nombre " + proyectoRequest.nombre());
        }
        return proyectoMapper.toResponse(proyectosRepository.save(proyectoMapper.toEntity(proyectoRequest)));
    }

    @Transactional
    public ProyectoResponse actualizarProyecto(Long id, ProyectoRequest proyectoRequest) {
        Proyecto proyecto = obtenerProyecto(id);
        if (proyectoRequest.fechaFin() != null) {
            if (proyectoRequest.fechaFin().isBefore(proyectoRequest.fechaInicio()) ||
                    proyectoRequest.fechaFin().isEqual(proyectoRequest.fechaInicio())){
                throw new BadRequestException("La fecha de fin debe ser posterior a la de inicio.");
            }
        }
        if (!proyecto.getNombre().equalsIgnoreCase(proyectoRequest.nombre())) {
            if (proyectosRepository.existsByNombreIgnoreCase(proyectoRequest.nombre())) {
                throw new ConflictException("Ya existe un proyecto con el nombre " + proyectoRequest.nombre());
            }
        }
        return proyectoMapper.toResponse(
                proyectosRepository.save(proyectoMapper.updateEntity(proyectoRequest, proyecto)));
    }

    @Transactional
    public ProyectoResponse cambiarEstado(Long id, ProyectoEstado proyectoEstado) {
        Proyecto proyecto = obtenerProyecto(id);
        proyecto.setEstado(proyectoEstado);
        return proyectoMapper.toResponse(proyectosRepository.save(proyecto));
    }

}
