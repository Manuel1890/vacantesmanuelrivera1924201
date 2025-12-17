package com.manuel_rivera.vacantes.repository;

import com.manuel_rivera.vacantes.entity.Vacante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacanteRepository extends JpaRepository<Vacante, Integer> {

    // Vacantes creadas por un Empleador específico
    List<Vacante> findByEmpleador_Id(Integer empleadorId);
}
