package com.manuel_rivera.vacantes.controller;

import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.entity.Solicitud;
import com.manuel_rivera.vacantes.entity.Usuario;
import com.manuel_rivera.vacantes.entity.Vacante;
import com.manuel_rivera.vacantes.repository.AspiranteRepository;
import com.manuel_rivera.vacantes.repository.EmpleadorRepository;
import com.manuel_rivera.vacantes.repository.UsuarioRepository;
import com.manuel_rivera.vacantes.service.SolicitudService;
import com.manuel_rivera.vacantes.service.VacanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class VacanteController {

    private final VacanteService vacanteService;
    private final SolicitudService solicitudService;
    private final AspiranteRepository aspiranteRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpleadorRepository empleadorRepository;

    public VacanteController(
            VacanteService vacanteService,
            SolicitudService solicitudService,
            AspiranteRepository aspiranteRepository,
            UsuarioRepository usuarioRepository,
            EmpleadorRepository empleadorRepository
    ) {
        this.vacanteService = vacanteService;
        this.solicitudService = solicitudService;
        this.aspiranteRepository = aspiranteRepository;
        this.usuarioRepository = usuarioRepository;
        this.empleadorRepository = empleadorRepository;
    }

    // ✅ PÚBLICO
    @GetMapping("/vacantes")
    public String listarVacantes(Model model) {
        model.addAttribute("vacantes", vacanteService.listarTodas());
        return "vacantes/lista";
    }

    // ✅ PÚBLICO
    @GetMapping("/vacantes/{id}")
    public String verDetalle(@PathVariable("id") Integer id, Model model) {
        Vacante vacante = vacanteService.buscarPorId(id);
        if (vacante == null) return "redirect:/vacantes";
        model.addAttribute("vacante", vacante);
        return "vacantes/detalle";
    }

    // ✅ EMPLEADOR/ADMIN: Mis vacantes
    @GetMapping("/empleadores/vacantes")
    public String misVacantes(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        Usuario u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null) return "redirect:/login";

        if (u.getRol() == Role.ADMIN) {
            model.addAttribute("vacantes", vacanteService.listarTodas());
        } else if (u.getRol() == Role.EMPLEADOR) {
            List<Vacante> mias = vacanteService.listarPorEmpleadorId(u.getId());
            model.addAttribute("vacantes", mias);
        } else {
            return "redirect:/vacantes";
        }

        return "empleadores/mis_vacantes";
    }

    // ✅ EMPLEADOR/ADMIN
    @GetMapping("/vacantes/nueva")
    public String nuevaVacante(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        Usuario u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null || (u.getRol() != Role.EMPLEADOR && u.getRol() != Role.ADMIN)) {
            return "redirect:/vacantes";
        }

        model.addAttribute("vacante", new Vacante());
        return "vacantes/form";
    }

    // ✅ EMPLEADOR/ADMIN
    @PostMapping("/vacantes/guardar")
    public String guardarVacante(@ModelAttribute Vacante vacante,
                                 Principal principal,
                                 RedirectAttributes ra) {
        if (principal == null) return "redirect:/login";

        Usuario u = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
        if (u == null || (u.getRol() != Role.EMPLEADOR && u.getRol() != Role.ADMIN)) {
            ra.addFlashAttribute("error", "No tienes permiso para crear vacantes.");
            return "redirect:/vacantes";
        }

        try {
            if (u.getRol() == Role.ADMIN) {
                var primero = empleadorRepository.findAll().stream().findFirst().orElse(null);
                if (primero == null) {
                    ra.addFlashAttribute("error", "No existe ningún empleador para asignar la vacante.");
                    return "redirect:/vacantes/nueva";
                }
                vacante.setEmpleador(primero);
            } else {
                var empleador = empleadorRepository.findById(u.getId()).orElse(null);
                if (empleador == null) {
                    ra.addFlashAttribute("error", "No se encontró el empleador.");
                    return "redirect:/vacantes/nueva";
                }
                vacante.setEmpleador(empleador);
            }

            vacanteService.guardar(vacante);
            ra.addFlashAttribute("success", "Vacante guardada correctamente.");
            return "redirect:/empleadores/vacantes";

        } catch (Exception e) {
            ra.addFlashAttribute("error", "No se pudo guardar la vacante.");
            return "redirect:/vacantes/nueva";
        }
    }

    // ✅ ASPIRANTE: Postular
    @PostMapping("/vacantes/{id}/postular")
    public String postular(@PathVariable("id") Integer vacanteId,
                           @RequestParam("cv") MultipartFile cv,
                           Principal principal,
                           RedirectAttributes ra) {

        if (principal == null) return "redirect:/login";

        var vacante = vacanteService.buscarPorId(vacanteId);
        if (vacante == null) {
            ra.addFlashAttribute("error", "La vacante no existe.");
            return "redirect:/vacantes";
        }

        if (cv == null || cv.isEmpty()) {
            ra.addFlashAttribute("error", "Debes subir tu CV en PDF.");
            return "redirect:/vacantes/" + vacanteId;
        }

        // tamaño (extra seguridad)
        long maxBytes = 5L * 1024 * 1024; // 5MB
        if (cv.getSize() > maxBytes) {
            ra.addFlashAttribute("error", "El CV es demasiado grande. Máximo 5MB.");
            return "redirect:/vacantes/" + vacanteId;
        }

        String filename = (cv.getOriginalFilename() == null) ? "" : cv.getOriginalFilename().toLowerCase();
        if (!filename.endsWith(".pdf")) {
            ra.addFlashAttribute("error", "El CV debe ser un archivo PDF.");
            return "redirect:/vacantes/" + vacanteId;
        }

        try {
            Usuario usuario = usuarioRepository.findByCorreo(principal.getName()).orElse(null);
            if (usuario == null || usuario.getRol() != Role.ASPIRANTE) {
                ra.addFlashAttribute("error", "Solo un aspirante puede postularse.");
                return "redirect:/vacantes/" + vacanteId;
            }

            var aspirante = aspiranteRepository.findById(usuario.getId()).orElse(null);
            if (aspirante == null) {
                ra.addFlashAttribute("error", "No se encontró el aspirante.");
                return "redirect:/vacantes/" + vacanteId;
            }

            // evitar duplicado
            var existe = solicitudService.buscarPorAspiranteYVacante(aspirante.getId(), vacante.getId()).orElse(null);
            if (existe != null) {
                ra.addFlashAttribute("success", "Ya estabas postulado a esta vacante.");
                return "redirect:/mis-postulaciones";
            }

            // guardar archivo
            String uploadDir = "uploads";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String originalName = (cv.getOriginalFilename() == null ? "cv.pdf" : cv.getOriginalFilename());
            String safeName = originalName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
            String uniqueName = UUID.randomUUID() + "_" + safeName;

            Path filePath = uploadPath.resolve(uniqueName);
            cv.transferTo(filePath.toFile());

            Solicitud solicitud = new Solicitud();
            solicitud.setAspirante(aspirante);
            solicitud.setVacante(vacante);
            solicitud.setCvNombre(originalName);
            solicitud.setCvRuta(uploadDir + "/" + uniqueName);

            solicitudService.guardar(solicitud);

            ra.addFlashAttribute("success", "Postulación enviada correctamente.");
            return "redirect:/mis-postulaciones";

        } catch (Exception e) {
            ra.addFlashAttribute("error", "No se pudo enviar tu postulación.");
            return "redirect:/vacantes/" + vacanteId;
        }
    }

}
