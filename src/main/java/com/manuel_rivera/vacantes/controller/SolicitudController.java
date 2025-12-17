package com.manuel_rivera.vacantes.controller;

import com.manuel_rivera.vacantes.emus.EstadoSolicitado;
import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.repository.UsuarioRepository;
import com.manuel_rivera.vacantes.service.SolicitudService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;

@Controller
public class SolicitudController {

    private final SolicitudService solicitudService;
    private final UsuarioRepository usuarioRepository;

    public SolicitudController(SolicitudService solicitudService, UsuarioRepository usuarioRepository) {
        this.solicitudService = solicitudService;
        this.usuarioRepository = usuarioRepository;
    }

    // ✅ EMPLEADOR: solo sus vacantes | ✅ ADMIN: todas
    @GetMapping("/solicitudes")
    public String listarSolicitudes(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        if (u.getRol() == Role.ADMIN) {
            model.addAttribute("solicitudes", solicitudService.listarTodas());
            return "solicitudes/lista";
        }

        if (u.getRol() == Role.EMPLEADOR) {
            model.addAttribute("solicitudes", solicitudService.listarPorEmpleador(u.getId()));
            return "solicitudes/lista";
        }

        return "redirect:/mis-postulaciones";
    }

    @PostMapping("/solicitudes/{id}/estado")
    public String cambiarEstado(@PathVariable("id") Integer id,
                                @RequestParam("estado") EstadoSolicitado estado,
                                @RequestParam(value = "nota", required = false) String nota,
                                Principal principal,
                                RedirectAttributes ra) {

        if (principal == null) return "redirect:/login";

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        try {
            if (u.getRol() == Role.ADMIN) {
                solicitudService.actualizarEstado(id, estado, nota);
                ra.addFlashAttribute("success", "Estado actualizado.");
                return "redirect:/solicitudes";
            }

            if (u.getRol() == Role.EMPLEADOR) {
                var ok = solicitudService.buscarPorIdYEmpleador(id, u.getId()).orElse(null);
                if (ok == null) {
                    ra.addFlashAttribute("error", "No tienes permiso para modificar esa solicitud.");
                    return "redirect:/solicitudes";
                }

                solicitudService.actualizarEstado(id, estado, nota);
                ra.addFlashAttribute("success", "Estado actualizado.");
                return "redirect:/solicitudes";
            }

            ra.addFlashAttribute("error", "Acceso no permitido.");
            return "redirect:/vacantes";

        } catch (Exception e) {
            ra.addFlashAttribute("error", "No se pudo actualizar el estado.");
            return "redirect:/solicitudes";
        }
    }

    // ✅ CV seguro
    @GetMapping("/solicitudes/{id}/cv")
    public ResponseEntity<Resource> verCv(@PathVariable("id") Integer id, Principal principal) {

        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        var solicitud = switch (u.getRol()) {
            case ADMIN -> solicitudService.buscarPorId(id);
            case EMPLEADOR -> solicitudService.buscarPorIdYEmpleador(id, u.getId()).orElse(null);
            case ASPIRANTE -> solicitudService.buscarPorIdYAspirante(id, u.getId()).orElse(null);
        };

        if (solicitud == null || solicitud.getCvRuta() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try {
            Path uploadsBase = Paths.get("uploads").toAbsolutePath().normalize();
            Path filePath = Paths.get(solicitud.getCvRuta()).toAbsolutePath().normalize();

            if (!filePath.startsWith(uploadsBase)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) return ResponseEntity.notFound().build();

            String nombre = (solicitud.getCvNombre() != null && !solicitud.getCvNombre().isBlank())
                    ? solicitud.getCvNombre()
                    : "cv.pdf";

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombre + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ✅ EMPLEADOR/ADMIN: ver solicitudes de UNA vacante (botón desde Mis Vacantes)
    @GetMapping("/empleadores/vacantes/{vacanteId}/solicitudes")
    public String solicitudesPorVacante(@PathVariable Integer vacanteId, Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        var u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        if (u.getRol() == Role.ADMIN) {
            model.addAttribute("solicitudes", solicitudService.listarPorVacante(vacanteId));
            return "empleadores/solicitudes_por_vacante";
        }

        if (u.getRol() == Role.EMPLEADOR) {
            model.addAttribute("solicitudes", solicitudService.listarPorVacanteYEmpleador(vacanteId, u.getId()));
            return "empleadores/solicitudes_por_vacante";
        }

        return "redirect:/vacantes";
    }
}
