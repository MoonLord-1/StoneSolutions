package com.yeirel.stonesolutions.repository;

import com.yeirel.stonesolutions.entidades.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MaterialesRepository extends JpaRepository<Material, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    @Query("SELECT m FROM Material m WHERE m.stockActual <= m.stockMinimo")
    List<Material> findConStockBajo();
}
