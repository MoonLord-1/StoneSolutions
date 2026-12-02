package com.yeirel.stonesolutions.repository;

import com.yeirel.stonesolutions.entidades.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProyectosRepository extends JpaRepository<Proyecto,Long> {
    boolean existsByNombreIgnoreCase(String nombreProyecto);
}
