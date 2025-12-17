package com.manuel_rivera.vacantes.config;

import com.manuel_rivera.vacantes.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class FixPasswordsRunner implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public FixPasswordsRunner(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        usuarioRepository.findAll().forEach(u -> {
            String pass = u.getContrasenaHash();
            if (pass != null && !pass.startsWith("$2")) {
                // era texto plano, lo convertimos a BCrypt conservando el mismo valor
                u.setContrasenaHash(passwordEncoder.encode(pass));
                usuarioRepository.save(u);
                System.out.println("✅ Password migrada a BCrypt para: " + u.getCorreo());
            }
        });
    }
}
