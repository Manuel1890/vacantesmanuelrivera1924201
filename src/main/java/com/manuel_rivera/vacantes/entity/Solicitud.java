package com.manuel_rivera.vacantes.entity;

import com.manuel_rivera.vacantes.emus.EstadoSolicitado;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "solicitud",
        indexes = {
                @Index(name = "idx_solicitud_aspirante", columnList = "aspirante_id"),
                @Index(name = "idx_solicitud_vacante", columnList = "vacante_id"),
                @Index(name = "idx_solicitud_estado", columnList = "estado"),
                @Index(name = "idx_solicitud_fecha", columnList = "fecha_solicitud")
        },
        uniqueConstraints = {
                // ✅ RECOMENDADO: 1 solicitud por aspirante por vacante
                @UniqueConstraint(name = "uk_solicitud_aspirante_vacante", columnNames = {"aspirante_id", "vacante_id"})
        }
)
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Un aspirante puede tener muchas solicitudes
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aspirante_id", nullable = false)
    private Aspirante aspirante;

    // Una vacante puede tener muchas solicitudes
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vacante_id", nullable = false)
    private Vacante vacante;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private EstadoSolicitado estado = EstadoSolicitado.PENDIENTE;

    @Column(name = "nota_reclutador", columnDefinition = "TEXT")
    private String notaReclutador;

    // Nombre original del archivo
    @Column(name = "cv_nombre", length = 255)
    private String cvNombre;

    // Ruta donde se guardó (ej: uploads/abc123.pdf)
    @Column(name = "cv_ruta", length = 500)
    private String cvRuta;

    @Column(nullable = false)
    private boolean activa = true;

    @PrePersist
    public void onCreate() {
        if (this.fechaSolicitud == null) this.fechaSolicitud = LocalDateTime.now();
        if (this.estado == null) this.estado = EstadoSolicitado.PENDIENTE;
    }
}
