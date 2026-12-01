package com.yeirel.stonesolutions.controller;

import com.yeirel.stonesolutions.dto.material.MaterialRequest;
import com.yeirel.stonesolutions.dto.material.MaterialResponse;
import com.yeirel.stonesolutions.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    public MaterialResponse crearMaterial(@Valid @RequestBody MaterialRequest materialRequest){
        MaterialResponse materialResponse = materialService.guardarMaterial(materialRequest);
        return materialResponse;
    }

    @PutMapping("/{id}")
    public MaterialResponse actualizarMaterial(@PathVariable Long id, @Valid @RequestBody MaterialRequest materialRequest){
        MaterialResponse materialResponse = materialService.actualizarMaterial(id,materialRequest);
        return materialResponse;
    }

    @DeleteMapping("/{id}")
    public void eliminarMaterialPorId(@PathVariable Long id){
        materialService.eliminarMaterial(id);
    }


}
