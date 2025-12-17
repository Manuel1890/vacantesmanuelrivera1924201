package com.manuel_rivera.vacantes.service;

import com.manuel_rivera.vacantes.entity.Vacante;
import com.manuel_rivera.vacantes.repository.VacanteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VacanteService {

    private final VacanteRepository vacanteRepository;

    public VacanteService(VacanteRepository vacanteRepository) {
        this.vacanteRepository = vacanteRepository;
    }

    public List<Vacante> listarTodas() {
        return vacanteRepository.findAll();
    }

    public Vacante buscarPorId(Integer id) {
        return vacanteRepository.findById(id).orElse(null);
    }

    public void guardar(Vacante vacante) {
        vacanteRepository.save(vacante);
    }

    // ✅ NUEVO: vacantes del empleador logueado
    public List<Vacante> listarPorEmpleadorId(Integer empleadorId) {
        return vacanteRepository.findByEmpleador_Id(empleadorId);
    }
}
