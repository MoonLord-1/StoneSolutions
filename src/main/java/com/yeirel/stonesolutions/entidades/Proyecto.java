package com.yeirel.stonesolutions.entidades;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "proyectos")
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    private String cliente;
    private String direccion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costoEstimado;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioCobrar;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montoPagado = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProyectoEstado estado = ProyectoEstado.PENDIENTE;


    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;

    public EstadoDePago calcularEstadoPago() {
        if (montoPagado.compareTo(BigDecimal.ZERO) <= 0) {
            return EstadoDePago.PENDIENTE;
        }
        if (montoPagado.compareTo(precioCobrar) >= 0) {
            return EstadoDePago.COMPLETO;
        }
        return EstadoDePago.PARCIAL;
    }






}
