package com.manuel_rivera.vacantes.controller;

import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.repository.UsuarioRepository;
import com.manuel_rivera.vacantes.service.SolicitudService;
import com.manuel_rivera.vacantes.service.VacanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/empleadores")
public class EmpleadorController {

    private final VacanteService vacanteService;
    private final SolicitudService solicitudService;
    private final UsuarioRepository usuarioRepository;

    public EmpleadorController(VacanteService vacanteService,
                               SolicitudService solicitudService,
                               UsuarioRepository usuarioRepository) {
        this.vacanteService = vacanteService;
        this.solicitudService = solicitudService;
        this.usuarioRepository = usuarioRepository;
    }

    // ✅ 1) Panel: MIS VACANTES
    // URL: /empleador/mis-vacantes
    @GetMapping("/mis-vacantes")
    public String misVacantes(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        if (u.getRol() != Role.EMPLEADOR && u.getRol() != Role.ADMIN) {
            return "redirect:/vacantes";
        }

        // empleador ve sus vacantes, admin puede ver todas
        if (u.getRol() == Role.ADMIN) {
            model.addAttribute("vacantes", vacanteService.listarTodas());
        } else {
            model.addAttribute("vacantes", vacanteService.listarPorEmpleadorId(u.getId()));
        }

        return "empleadores/mis_vacantes";
    }

    // ✅ 2) Ver solicitudes de una vacante específica
    // URL: /empleador/vacantes/{id}/solicitudes
    @GetMapping("/vacantes/{id}/solicitudes")
    public String solicitudesDeVacante(@PathVariable("id") Integer vacanteId,
                                       Model model,
                                       Principal principal) {
        if (principal == null) return "redirect:/login";

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        if (u.getRol() != Role.EMPLEADOR && u.getRol() != Role.ADMIN) {
            return "redirect:/vacantes";
        }

        // ✅ Seguridad: empleador solo puede ver solicitudes de SUS vacantes
        var vacante = vacanteService.buscarPorId(vacanteId);
        if (vacante == null) return "redirect:/empleadores/mis-vacantes";

        if (u.getRol() == Role.EMPLEADOR) {
            if (vacante.getEmpleador() == null || !vacante.getEmpleador().getId().equals(u.getId())) {
                return "redirect:/empleadores/mis-vacantes";
            }
        }

        // Traemos solicitudes del empleador y filtramos por vacante
        var todas = (u.getRol() == Role.ADMIN)
                ? solicitudService.listarTodas()
                : solicitudService.listarPorEmpleador(u.getId());

        var deEstaVacante = todas.stream()
                .filter(s -> s.getVacante() != null && s.getVacante().getId().equals(vacanteId))
                .toList();

        model.addAttribute("vacante", vacante);
        model.addAttribute("solicitudes", deEstaVacante);

        return "empleadores/solicitudes_por_vacante";
    }
}
