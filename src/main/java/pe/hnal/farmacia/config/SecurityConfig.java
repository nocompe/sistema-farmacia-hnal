package pe.hnal.farmacia.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static pe.hnal.farmacia.model.Rol.*;

/** Control de acceso por rol (Módulo de Seguridad). */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, LoginExitosoHandler loginExitoso) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/recuperar/**", "/css/**", "/js/**", "/img/**", "/fonts/**", "/favicon.ico", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole(ADMIN)
                .requestMatchers("/compras/documentos/**").hasAnyRole(JEFE_COMPRAS, JEFE_FARMACIA)
                .requestMatchers("/compras/informes/**").hasRole(JEFE_FARMACIA)
                .requestMatchers("/dispensacion/faltantes/**").hasAnyRole(FARMACEUTICO, JEFE_FARMACIA, JEFE_COMPRAS)
                .requestMatchers("/dispensacion/**").hasRole(FARMACEUTICO)
                .requestMatchers("/caja/**").hasRole(CAJA)
                .requestMatchers("/paciente/**").hasRole(PACIENTE)
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .successHandler(loginExitoso)
                .failureHandler((req, res, ex) -> res.sendRedirect(req.getContextPath()
                        + (ex instanceof DisabledException ? "/login?inactivo" : "/login?error")))
                .permitAll())
            // CUS-23 Cerrar Sesión lo atiende UsuarioController.cerrarSesion() (POST /salir)
            .logout(logout -> logout.disable())
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
