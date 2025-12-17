package com.manuel_rivera.vacantes.config;

import com.manuel_rivera.vacantes.emus.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✅ IMPORTANTE: obligar a usar TU usuarioService
    @Bean
    public DaoAuthenticationProvider authProvider(UserDetailsService userDetailsService,
                                                  PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           DaoAuthenticationProvider authProvider) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(authProvider)

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/registro", "/css/**", "/img/**", "/js/**").permitAll()

                        // público
                        .requestMatchers(HttpMethod.GET, "/vacantes", "/vacantes/*").permitAll()

                        // aspirante
                        .requestMatchers(HttpMethod.GET, "/mis-postulaciones").hasRole(Role.ASPIRANTE.name())
                        .requestMatchers(HttpMethod.POST, "/vacantes/*/postular").hasRole(Role.ASPIRANTE.name())

                        // CV
                        .requestMatchers(HttpMethod.GET, "/solicitudes/*/cv").authenticated()

                        // empleador/admin
                        .requestMatchers("/empleadores/**").hasAnyRole(Role.EMPLEADOR.name(), Role.ADMIN.name())
                        .requestMatchers("/vacantes/nueva", "/vacantes/guardar").hasAnyRole(Role.EMPLEADOR.name(), Role.ADMIN.name())
                        .requestMatchers("/solicitudes/**").hasAnyRole(Role.EMPLEADOR.name(), Role.ADMIN.name())

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {
                            if (hasRole(authentication, "ROLE_" + Role.EMPLEADOR.name()) ||
                                    hasRole(authentication, "ROLE_" + Role.ADMIN.name())) {
                                response.sendRedirect("/solicitudes");
                            } else {
                                response.sendRedirect("/vacantes");
                            }
                        })
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().contains(new SimpleGrantedAuthority(role));
    }
}
