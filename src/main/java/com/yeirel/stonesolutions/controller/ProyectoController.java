package com.yeirel.stonesolutions.controller;

import com.yeirel.stonesolutions.dto.proyecto.EstadoRequest;
import com.yeirel.stonesolutions.dto.proyecto.PagoRequest;
import com.yeirel.stonesolutions.dto.proyecto.ProyectoRequest;
import com.yeirel.stonesolutions.dto.proyecto.ProyectoResponse;
import com.yeirel.stonesolutions.entidades.Proyecto;
import com.yeirel.stonesolutions.service.ProyectoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;


    @GetMapping
    public List<ProyectoResponse> obtenerProyectos(){
        return proyectoService.obtenerProyectos();
    }

    @GetMapping("/{id}")
    public ProyectoResponse obtenerProyecto(@PathVariable Long id){
        return proyectoService.obtenerProyectoPorId(id);
    }

    @PostMapping("/{id}/pagos")
    public ProyectoResponse registrarPago(@Valid @RequestBody PagoRequest pagoRequest, @PathVariable Long id){
        return proyectoService.crearPago(id, pagoRequest);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProyectoResponse crearProyecto(@Valid @RequestBody ProyectoRequest proyectoRequest){
        return proyectoService.crearProyecto(proyectoRequest);
    }

    @PutMapping("/{id}")
    public ProyectoResponse actualizarProyecto(@Valid @RequestBody ProyectoRequest proyectoRequest, @PathVariable Long id){
        return proyectoService.actualizarProyecto(id, proyectoRequest);
    }

    @PatchMapping("/{id}/estado")
    public ProyectoResponse cambiarEstadoProyecto(@PathVariable Long id, @Valid @RequestBody EstadoRequest estadoRequest){
        return proyectoService.cambiarEstado(id,estadoRequest.estado());
    }


}
