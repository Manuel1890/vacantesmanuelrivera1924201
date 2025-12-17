package com.manuel_rivera.vacantes.repository;

import com.manuel_rivera.vacantes.entity.Empleador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpleadorRepository extends JpaRepository<Empleador, Integer> {
    Optional<Empleador> findByCorreo(String correo);
}
