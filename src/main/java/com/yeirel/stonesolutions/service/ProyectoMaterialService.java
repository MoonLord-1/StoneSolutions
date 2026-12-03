package com.yeirel.stonesolutions.service;

import com.yeirel.stonesolutions.dto.proyecto.ProyectoResponse;
import com.yeirel.stonesolutions.dto.proyectoMaterial.ActualizarAsignacionRequest;
import com.yeirel.stonesolutions.dto.proyectoMaterial.ProyectoMaterialRequest;
import com.yeirel.stonesolutions.dto.proyectoMaterial.ProyectoMaterialResponse;
import com.yeirel.stonesolutions.entidades.Material;
import com.yeirel.stonesolutions.entidades.Proyecto;
import com.yeirel.stonesolutions.entidades.ProyectoEstado;
import com.yeirel.stonesolutions.entidades.ProyectoMaterial;
import com.yeirel.stonesolutions.exceptions.BadRequestException;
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
    public List<ProyectoMaterialResponse> obtenerMaterialesPorProyecto(Long id) {
        proyectoService.obtenerProyecto(id);
        return proyectoMaterialMapper.toResponseList(proyectoMaterialRepository.findByProyectoId(id));
    }

    ProyectoMaterial obtenerProyectoMaterial(Long id) {
        return proyectoMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto material no encontrado"));
    }

    @Transactional
    public ProyectoMaterialResponse asignarProyectoMaterial(ProyectoMaterialRequest request) {
        Proyecto proyecto = proyectoService.obtenerProyecto(request.idProyecto());
        Material material = materialService.buscarMaterial(request.idMaterial());

        if (proyectoMaterialRepository.existsByProyectoIdAndMaterialId(request.idProyecto(), request.idMaterial())) {
            throw new ConflictException("Este material ya está asignado al proyecto.");
        }
        if (!proyectoMaterialRepository.existsByProyectoId(request.idProyecto())) {
            proyectoService.iniciarProyecto(proyecto);
        }
        if (proyecto.getEstado() == ProyectoEstado.CANCELADO || proyecto.getEstado() == ProyectoEstado.FINALIZADO) {
            throw new ConflictException("No se puede asignar materiales a un proyecto con este estado: " + proyecto.getEstado());
        }
        materialService.descontarStock(material, request.cantidadUsada());

        ProyectoMaterial nuevoRegistro = proyectoMaterialMapper.toEntity(request);
        nuevoRegistro.setProyecto(proyecto);
        nuevoRegistro.setMaterial(material);

        return proyectoMaterialMapper.toResponse(proyectoMaterialRepository.save(nuevoRegistro));
    }

    @Transactional
    public ProyectoMaterialResponse actualizarAsignacion(Long id, ActualizarAsignacionRequest request) {
        ProyectoMaterial asignacion = obtenerProyectoMaterial(id);
        ProyectoEstado estado = asignacion.getProyecto().getEstado();

        if (estado == ProyectoEstado.FINALIZADO || estado == ProyectoEstado.CANCELADO) {
            throw new ConflictException("No se pueden modificar los materiales de un proyecto " + estado + ".");
        }

        int diferencia = request.cantidadUsada() - asignacion.getCantidadUsada();

        if (diferencia > 0) {
            materialService.descontarStock(asignacion.getMaterial(), diferencia);
        } else if (diferencia < 0) {
            materialService.devolverMaterial(asignacion.getMaterial(), -diferencia);
        }

        asignacion.setCantidadUsada(request.cantidadUsada());
        return proyectoMaterialMapper.toResponse(proyectoMaterialRepository.save(asignacion));
    }
    @Transactional
    public ProyectoResponse cancelarProyecto(Long idProyecto, boolean devolverMateriales) {
        Proyecto proyecto = proyectoService.obtenerProyecto(idProyecto);
        proyectoService.cancelar(proyecto);

        if (devolverMateriales) {
            List<ProyectoMaterial> asignaciones = proyectoMaterialRepository.findByProyectoId(idProyecto);
            asignaciones.forEach(asignacion ->
                    materialService.devolverMaterial(asignacion.getMaterial(), asignacion.getCantidadUsada()));
            proyectoMaterialRepository.deleteAll(asignaciones);
        }

        return proyectoService.obtenerProyectoPorId(idProyecto);
    }

    @Transactional
    public void registrarDevolucion(Long id,int cantidadDevuelta) {
        ProyectoMaterial asignacion = obtenerProyectoMaterial(id);
        ProyectoEstado estado = asignacion.getProyecto().getEstado();

        if (estado == ProyectoEstado.FINALIZADO || estado == ProyectoEstado.CANCELADO) {
            throw new ConflictException("No se pueden devolver materiales de un proyecto " + estado + ".");
        }
        if (cantidadDevuelta <= 0) {
            throw new BadRequestException("La cantidad devuelta debe ser mayor que cero.");
        }
        if (cantidadDevuelta > asignacion.getCantidadUsada()) {
            throw new BadRequestException("La cantidad devuelta supera la asignada. Asignado: "
                    + asignacion.getCantidadUsada() + ".");
        }

        materialService.devolverMaterial(asignacion.getMaterial(), cantidadDevuelta);

        int restante = asignacion.getCantidadUsada() - cantidadDevuelta;
        if (restante == 0) {
            proyectoMaterialRepository.delete(asignacion);
        } else {
            asignacion.setCantidadUsada(restante);
            proyectoMaterialRepository.save(asignacion);
        }
    }


}
