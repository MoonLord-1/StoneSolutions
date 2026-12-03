package com.yeirel.stonesolutions.repository;


import com.yeirel.stonesolutions.entidades.ProyectoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface ProyectoMaterialRepository extends JpaRepository<ProyectoMaterial, Long> {
    List<ProyectoMaterial> findByProyectoId(Long id);

    boolean existsByProyectoId(Long id);
    boolean existsByMaterialId(Long materialId);
    boolean existsByProyectoIdAndMaterialId(Long proyectoId, Long materialId);
}
