package cl.corpaliv.vinculacion.config;

import cl.corpaliv.vinculacion.model.Gestor;
import cl.corpaliv.vinculacion.model.RolUsuario;
import cl.corpaliv.vinculacion.model.Usuario;
import cl.corpaliv.vinculacion.repository.GestorRepository;
import cl.corpaliv.vinculacion.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(
            UsuarioRepository usuarioRepository,
            GestorRepository gestorRepository
    ) {
        return username -> usuarioRepository
                .findByNombreUsuarioAndActivoTrue(username)
                .map(usuario -> User.withUsername(usuario.nombreUsuario)
                        .password(usuario.passwordHash)
                        .roles(usuario.rol == null
                                ? "COLABORADOR"
                                : usuario.rol.name())
                        .build())
                .or(() -> gestorRepository
                        .findByNombreUsuarioAndActivoTrue(username)
                        .map(gestor -> User.withUsername(gestor.nombreUsuario)
                                .password(gestor.passwordHash)
                                .roles("GESTOR")
                                .build()))
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    CommandLineRunner seedGestor(
            GestorRepository repo,
            PasswordEncoder encoder,
            @Value("${CORPALIV_GESTOR_USER:}") String user,
            @Value("${CORPALIV_GESTOR_PASSWORD:}") String password
    ) {
        return args -> {
            if (!user.isBlank()
                    && !password.isBlank()
                    && repo.findByNombreUsuarioAndActivoTrue(user).isEmpty()) {
                repo.save(new Gestor(user, encoder.encode(password)));
            }
        };
    }

    @Bean
    CommandLineRunner seedAdministrador(
            UsuarioRepository repo,
            PasswordEncoder encoder,
            @Value("${CORPALIV_ADMIN_USER:}") String user,
            @Value("${CORPALIV_ADMIN_EMAIL:}") String email,
            @Value("${CORPALIV_ADMIN_PASSWORD:}") String password
    ) {
        return args -> {
            if (user.isBlank() || email.isBlank() || password.isBlank()) {
                return;
            }

            var cuentaExistente = repo.findByNombreUsuarioIgnoreCase(user);

            if (cuentaExistente.isPresent()) {
                Usuario existente = cuentaExistente.get();

                if (existente.rol != RolUsuario.ADMINISTRADOR || !existente.activo) {
                    throw new IllegalStateException(
                            "El usuario configurado como administrador ya existe "
                                    + "con otro rol o está desactivado"
                    );
                }

                return;
            }

            if (repo.existsByCorreoIgnoreCase(email)) {
                throw new IllegalStateException(
                        "El correo configurado para el administrador ya está registrado"
                );
            }

            repo.save(new Usuario(
                    "Administrador CORPALIV",
                    email.trim().toLowerCase(),
                    user.trim(),
                    encoder.encode(password),
                    RolUsuario.ADMINISTRADOR
            ));
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SeguimientoRateLimit filtro
    ) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/solicitudes").permitAll()
                        .requestMatchers(HttpMethod.GET, "/seguimiento/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cuentas/registro").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cuentas/recuperar-clave").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cuentas/restablecer-clave").permitAll()
                        .requestMatchers(HttpMethod.GET, "/cuentas/perfil")
                        .hasRole("COLABORADOR")
                        .requestMatchers(HttpMethod.PUT, "/cuentas/perfil")
                        .hasRole("COLABORADOR")
                        .requestMatchers(HttpMethod.GET, "/cuentas/mis-solicitudes")
                        .hasRole("COLABORADOR")
                        .requestMatchers("/admin/usuarios/**")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers("/admin/**")
                        .hasAnyRole("GESTOR", "ADMINISTRADOR")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults())
                .addFilterBefore(
                        filtro,
                        org.springframework.security.web.authentication.www.BasicAuthenticationFilter.class
                )
                .build();
    }
}