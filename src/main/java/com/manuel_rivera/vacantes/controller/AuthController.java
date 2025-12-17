package com.manuel_rivera.vacantes.controller;

import com.manuel_rivera.vacantes.entity.Usuario;
import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Role.values());
        return "registro";
    }

    @PostMapping("/registro")
    public String guardarRegistro(@ModelAttribute Usuario usuario,
                                  @RequestParam("rolSeleccionado") Role rolSeleccionado,
                                  @RequestParam("passwordPlano") String passwordPlano) {

        try {
            usuarioService.registrarUsuario(usuario, rolSeleccionado, passwordPlano);
            return "redirect:/login?registered";
        } catch (Exception e) {
            return "redirect:/registro?error";
        }
    }
}
