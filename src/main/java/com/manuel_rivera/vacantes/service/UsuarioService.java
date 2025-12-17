package com.manuel_rivera.vacantes.service;

import com.manuel_rivera.vacantes.emus.Role;
import com.manuel_rivera.vacantes.entity.Aspirante;
import com.manuel_rivera.vacantes.entity.Empleador;
import com.manuel_rivera.vacantes.entity.Usuario;
import com.manuel_rivera.vacantes.repository.AspiranteRepository;
import com.manuel_rivera.vacantes.repository.EmpleadorRepository;
import com.manuel_rivera.vacantes.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final AspiranteRepository aspiranteRepository;
    private final EmpleadorRepository empleadorRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            AspiranteRepository aspiranteRepository,
            EmpleadorRepository empleadorRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.aspiranteRepository = aspiranteRepository;
        this.empleadorRepository = empleadorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ✅ LOGIN: Spring Security
    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {

        Usuario u = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("No existe usuario con correo: " + correo));

        return new org.springframework.security.core.userdetails.User(
                u.getCorreo(),
                u.getContrasenaHash(),
                u.isActivo(),
                true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().name()))
        );
    }

    // ✅ REGISTRO: crea la fila en usuario + fila en aspirante/empleador (JOINED)
    public void registrarUsuario(Usuario base, Role rolSeleccionado, String passwordPlano) {

        // validar correo único
        if (usuarioRepository.findByCorreo(base.getCorreo()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con ese correo");
        }

        String hash = passwordEncoder.encode(passwordPlano);

        if (rolSeleccionado == Role.ASPIRANTE) {
            Aspirante a = new Aspirante();
            a.setNombre(base.getNombre());
            a.setCorreo(base.getCorreo());
            a.setContrasenaHash(hash);
            a.setRol(Role.ASPIRANTE);
            a.setActivo(true);
            a.setHabilidades(null); // opcional

            aspiranteRepository.save(a);
            return;
        }

        if (rolSeleccionado == Role.EMPLEADOR) {
            Empleador e = new Empleador();
            e.setNombre(base.getNombre());
            e.setCorreo(base.getCorreo());
            e.setContrasenaHash(hash);
            e.setRol(Role.EMPLEADOR);
            e.setActivo(true);
            e.setEmpresa("Sin empresa"); // luego lo editas si quieres

            empleadorRepository.save(e);
            return;
        }

        // ADMIN (no necesita tabla hija)
        Usuario u = new Usuario();
        u.setNombre(base.getNombre());
        u.setCorreo(base.getCorreo());
        u.setContrasenaHash(hash);
        u.setRol(Role.ADMIN);
        u.setActivo(true);

        usuarioRepository.save(u);
    }
}
