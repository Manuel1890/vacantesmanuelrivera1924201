package com.manuel_rivera.vacantes.controller;

import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.entity.Aspirante;
import com.manuel_rivera.vacantes.repository.AspiranteRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SeedController {

    private final AspiranteRepository aspiranteRepository;

    public SeedController(AspiranteRepository aspiranteRepository) {
        this.aspiranteRepository = aspiranteRepository;
    }

    @GetMapping("/seed/aspirante")
    public String crearAspiranteDePrueba() {

        // Si ya existe uno, no hacemos nada
        if (aspiranteRepository.count() > 0) {
            return "redirect:/vacantes";
        }

        Aspirante a = new Aspirante();
        a.setNombre("Aspirante Demo");
        a.setCorreo("aspirante@demo.com");
        a.setContrasenaHash("123"); // por ahora simple
        a.setRol(Role.ASPIRANTE);
        a.setHabilidades("Java, Spring Boot");

        aspiranteRepository.save(a);

        return "redirect:/vacantes";
    }
}
