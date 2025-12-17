package com.manuel_rivera.vacantes.controller;

import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.repository.UsuarioRepository;
import com.manuel_rivera.vacantes.service.SolicitudService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class AspiranteController {

    private final SolicitudService solicitudService;
    private final UsuarioRepository usuarioRepository;

    public AspiranteController(SolicitudService solicitudService, UsuarioRepository usuarioRepository) {
        this.solicitudService = solicitudService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/mis-postulaciones")
    public String misPostulaciones(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        if (u.getRol() != Role.ASPIRANTE) return "redirect:/vacantes";

        model.addAttribute("solicitudes", solicitudService.listarPorAspirante(u.getId()));
        return "aspirantes/mis_postulaciones";
    }
}
