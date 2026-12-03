package com.yeirel.stonesolutions.service;


import com.yeirel.stonesolutions.dto.proyecto.PagoRequest;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProyectoService {
    private final ProyectosRepository proyectosRepository;
    private final ProyectoMapper proyectoMapper;


     Proyecto obtenerProyecto(Long idProyecto) {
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
                    proyectoRequest.fechaFin().isEqual(proyectoRequest.fechaInicio())) {
                throw new BadRequestException("La fecha de fin debe ser posterior a la de inicio.");
            }
        }
        if (proyectosRepository.existsByNombreIgnoreCase(proyectoRequest.nombre())) {
            throw new ConflictException("Ya existe un proyecto con el nombre " + proyectoRequest.nombre());
        }
        if (proyectoRequest.montoPagado() != null && proyectoRequest.montoPagado().compareTo(proyectoRequest.precioCobrar()) > 0) {
            throw new BadRequestException("El monto pagado es superior al monto a pagar.");
        }
        return proyectoMapper.toResponse(proyectosRepository.save(proyectoMapper.toEntity(proyectoRequest)));
    }

    @Transactional
    public ProyectoResponse crearPago(Long idProyecto, PagoRequest pagoRequest) {
        Proyecto proyecto = obtenerProyecto(idProyecto);

        if (proyecto.getEstado() == ProyectoEstado.CANCELADO) {
            throw new ConflictException("No se puede registrar un pago en un proyecto cancelado.");
        }

        BigDecimal nuevoTotal = proyecto.getMontoPagado().add(pagoRequest.monto());

        if (nuevoTotal.compareTo(proyecto.getPrecioCobrar()) > 0) {
            BigDecimal saldo = proyecto.getPrecioCobrar().subtract(proyecto.getMontoPagado());
            throw new BadRequestException("El pago supera el saldo pendiente. Saldo: " + saldo
                    + ", pago recibido: " + pagoRequest.monto() + ".");
        }

        proyecto.setMontoPagado(nuevoTotal);
        return proyectoMapper.toResponse(proyecto);
    }

    @Transactional
    public ProyectoResponse actualizarProyecto(Long id, ProyectoRequest proyectoRequest) {
        Proyecto proyecto = obtenerProyecto(id);

        if (proyecto.getEstado() == ProyectoEstado.CANCELADO || proyecto.getEstado() == ProyectoEstado.FINALIZADO) {
            throw new ConflictException("No puedes actualizar este proyecto.");
        }

        if (proyectoRequest.precioCobrar().compareTo(proyecto.getMontoPagado()) < 0) {
            throw new ConflictException("No puedes actualizar el monto a cobrar, es menor que el monto pagado.");
        }

        if (proyectoRequest.fechaFin() != null) {
            if (proyectoRequest.fechaFin().isBefore(proyectoRequest.fechaInicio()) ||
                    proyectoRequest.fechaFin().isEqual(proyectoRequest.fechaInicio())) {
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

    private static final Map<ProyectoEstado, Set<ProyectoEstado>> TRANSICIONES = Map.of(
            ProyectoEstado.PENDIENTE, Set.of(),
            ProyectoEstado.INICIADO, Set.of(ProyectoEstado.PAUSADO, ProyectoEstado.FINALIZADO),
            ProyectoEstado.PAUSADO, Set.of(ProyectoEstado.INICIADO),
            ProyectoEstado.FINALIZADO, Set.of(),
            ProyectoEstado.CANCELADO, Set.of()
    );

    void iniciarProyecto(Proyecto proyecto) {

        if (proyecto.getEstado() == ProyectoEstado.CANCELADO || proyecto.getEstado() == ProyectoEstado.FINALIZADO) {
            throw new ConflictException("No se pueden añadir materiales a un proyecto " + proyecto.getEstado() + ".");
        }
        if (proyecto.getEstado() == ProyectoEstado.PENDIENTE) {
            proyecto.setEstado(ProyectoEstado.INICIADO);
        }
        proyectosRepository.save(proyecto);
    }
    void cancelar(Proyecto proyecto) {
        ProyectoEstado estado = proyecto.getEstado();

        if (estado == ProyectoEstado.CANCELADO) {
            throw new ConflictException("El proyecto ya está cancelado.");
        }
        if (estado == ProyectoEstado.INICIADO || estado == ProyectoEstado.FINALIZADO) {
            throw new ConflictException("No se puede cancelar un proyecto " + estado + ".");
        }
        proyecto.setEstado(ProyectoEstado.CANCELADO);
    }

    @Transactional
    public ProyectoResponse cambiarEstado(Long id, ProyectoEstado nuevoEstado) {
        Proyecto proyecto = obtenerProyecto(id);
        ProyectoEstado actual = proyecto.getEstado();

        if (nuevoEstado== ProyectoEstado.CANCELADO) {
            throw new BadRequestException("Para cancelar un proyecto use la operación de cancelación.");
        }
        if (actual == nuevoEstado) {
            throw new ConflictException("El proyecto ya está en estado " + actual + ".");
        }
        if (!TRANSICIONES.get(actual).contains(nuevoEstado)) {
            throw new ConflictException("No se puede pasar de " + actual + " a " + nuevoEstado + ".");
        }
        proyecto.setEstado(nuevoEstado);
        return proyectoMapper.toResponse(proyecto);
    }
}
