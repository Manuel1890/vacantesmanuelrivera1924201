package com.manuel_rivera.vacantes.repository;

import com.manuel_rivera.vacantes.entity.Aspirante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AspiranteRepository extends JpaRepository<Aspirante, Integer> {
    Optional<Aspirante> findByCorreo(String correo);
}
