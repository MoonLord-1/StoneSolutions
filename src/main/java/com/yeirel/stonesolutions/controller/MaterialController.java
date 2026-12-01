package com.yeirel.stonesolutions.controller;

import com.yeirel.stonesolutions.dto.material.MaterialRequest;
import com.yeirel.stonesolutions.dto.material.MaterialResponse;
import com.yeirel.stonesolutions.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/materiales")
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public List<MaterialResponse> obtenerMateriales(){
        return materialService.obtenerTodosMateriales();
    }
    @GetMapping("/stock-bajo")
    public List<MaterialResponse> obtenerMaterialesPorStockBajo(){
        return materialService.obtenerMaterialesPorStockBajo();
    }

    @GetMapping("/{id}")
    public MaterialResponse obtenerMaterialPorId(@PathVariable Long id){
        return materialService.obtenerMaterialPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResponse crearMaterial(@Valid @RequestBody MaterialRequest materialRequest){
        return materialService.guardarMaterial(materialRequest);
    }

    @PutMapping("/{id}")
    public MaterialResponse actualizarMaterial(@PathVariable Long id, @Valid @RequestBody MaterialRequest materialRequest){
        return materialService.actualizarMaterial(id,materialRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarMaterialPorId(@PathVariable Long id){
        materialService.eliminarMaterial(id);
    }


}
