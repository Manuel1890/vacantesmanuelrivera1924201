package com.manuel_rivera.vacantes.repository;

import com.manuel_rivera.vacantes.entity.Solicitud;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudRepository extends JpaRepository<Solicitud, Integer> {

    // =========================
    // ✅ CON FETCH (para Thymeleaf: s.vacante.titulo sin LazyInitializationException)
    // =========================

    @Override
    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    List<Solicitud> findAll();

    @Override
    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    Optional<Solicitud> findById(Integer id);

    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    List<Solicitud> findByVacante_Empleador_Id(Integer empleadorId);

    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    List<Solicitud> findByAspirante_Id(Integer aspiranteId);

    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    Optional<Solicitud> findByIdAndVacante_Empleador_Id(Integer id, Integer empleadorId);

    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    Optional<Solicitud> findByIdAndAspirante_Id(Integer id, Integer aspiranteId);

    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    List<Solicitud> findByVacante_Id(Integer vacanteId);

    @EntityGraph(attributePaths = {"vacante", "vacante.empleador", "aspirante"})
    List<Solicitud> findByVacante_IdAndVacante_Empleador_Id(Integer vacanteId, Integer empleadorId);

    // =========================
    // ✅ ESTE SE QUEDA NORMAL (solo es validación de duplicado, no necesitas fetch)
    // =========================
    Optional<Solicitud> findByAspirante_IdAndVacante_Id(Integer aspiranteId, Integer vacanteId);
}
