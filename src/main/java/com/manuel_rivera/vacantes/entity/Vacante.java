package com.manuel_rivera.vacantes.entity;

import com.manuel_rivera.vacantes.emus.EstadoVacante;
import com.manuel_rivera.vacantes.emus.TipoTrabajo;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vacante")
public class Vacante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Relación: muchas vacantes pertenecen a un empleador
    @ManyToOne(optional = false)
    @JoinColumn(name = "empleador_id")
    private Empleador empleador;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String requisitos;

    @Column(length = 150)
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_trabajo", length = 30)
    private TipoTrabajo tipoTrabajo;

    private BigDecimal salario;

    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EstadoVacante estado = EstadoVacante.BORRADOR;

    @PrePersist
    public void onCreate() {
        this.fechaPublicacion = LocalDateTime.now();
    }
}
