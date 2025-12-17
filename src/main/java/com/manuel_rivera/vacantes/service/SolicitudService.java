package com.manuel_rivera.vacantes.service;

import com.manuel_rivera.vacantes.emus.EstadoSolicitado;
import com.manuel_rivera.vacantes.entity.Solicitud;
import com.manuel_rivera.vacantes.repository.SolicitudRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;

    public SolicitudService(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }

    // ADMIN
    public List<Solicitud> listarTodas() {
        return solicitudRepository.findAll();
    }

    // EMPLEADOR
    public List<Solicitud> listarPorEmpleador(Integer empleadorId) {
        return solicitudRepository.findByVacante_Empleador_Id(empleadorId);
    }

    // ASPIRANTE
    public List<Solicitud> listarPorAspirante(Integer aspiranteId) {
        return solicitudRepository.findByAspirante_Id(aspiranteId);
    }

    // Por ID (sin seguridad)
    public Solicitud buscarPorId(Integer id) {
        return solicitudRepository.findById(id).orElse(null);
    }

    // Seguridad
    public Optional<Solicitud> buscarPorIdYEmpleador(Integer solicitudId, Integer empleadorId) {
        return solicitudRepository.findByIdAndVacante_Empleador_Id(solicitudId, empleadorId);
    }

    public Optional<Solicitud> buscarPorIdYAspirante(Integer solicitudId, Integer aspiranteId) {
        return solicitudRepository.findByIdAndAspirante_Id(solicitudId, aspiranteId);
    }

    // ✅ Evitar duplicado
    public Optional<Solicitud> buscarPorAspiranteYVacante(Integer aspiranteId, Integer vacanteId) {
        return solicitudRepository.findByAspirante_IdAndVacante_Id(aspiranteId, vacanteId);
    }

    // ✅ Por vacante
    public List<Solicitud> listarPorVacante(Integer vacanteId) {
        return solicitudRepository.findByVacante_Id(vacanteId);
    }

    public List<Solicitud> listarPorVacanteYEmpleador(Integer vacanteId, Integer empleadorId) {
        return solicitudRepository.findByVacante_IdAndVacante_Empleador_Id(vacanteId, empleadorId);
    }

    public void guardar(Solicitud s) {
        solicitudRepository.save(s);
    }

    public void actualizarEstado(Integer id, EstadoSolicitado estado, String nota) {
        Solicitud s = solicitudRepository.findById(id).orElse(null);
        if (s == null) return;

        s.setEstado(estado);
        s.setNotaReclutador(nota);
        solicitudRepository.save(s);
    }
}
