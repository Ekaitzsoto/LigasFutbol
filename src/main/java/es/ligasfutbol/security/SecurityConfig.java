package es.ligasfutbol.security;

import java.util.Set;

import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.services.UsuarioService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {

    private static final Set<String> SECCIONES_DE_VISTA = Set.of(
            "/WEB-INF/jsp/organizacion/organizacion_equipos.jsp",
            "/WEB-INF/jsp/organizacion/organizacion_grupos_fase.jsp",
            "/WEB-INF/jsp/organizacion/organizacion_arbitros.jsp",
            "/WEB-INF/jsp/organizacion/organizacion_calendario_fase.jsp",
            "/WEB-INF/jsp/equipo/equipo_partidos.jsp",
            "/WEB-INF/jsp/equipo/equipo_fichas.jsp",
            "/WEB-INF/jsp/equipo/equipo_capitan.jsp",
            "/WEB-INF/jsp/equipo/equipo_campos_formulario.jsp",
            "/WEB-INF/jsp/torneo/torneo_clasificacion.jsp",
            "/WEB-INF/jsp/torneo/torneo_jornadas.jsp");

    @Autowired
    private UsuarioService usuarioService;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        var proveedor = new DaoAuthenticationProvider(usuarioService);
        proveedor.setPasswordEncoder(passwordEncoder());

        return http.authenticationProvider(proveedor)
                .authorizeHttpRequests(permisos -> permisos
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers(peticion -> peticion.getDispatcherType() == DispatcherType.INCLUDE
                        && peticion.getAttribute(RequestDispatcher.INCLUDE_SERVLET_PATH) instanceof String ruta
                        && (ruta.startsWith("/WEB-INF/jsp/comun/") || SECCIONES_DE_VISTA.contains(ruta))).permitAll()
                .requestMatchers(HttpMethod.GET, "/error", "/torneo/{idTorneo:[0-9]+}").permitAll()
                .requestMatchers(HttpMethod.GET, "/mi-area").authenticated()
                .requestMatchers(HttpMethod.GET, "/torneo/nuevo").hasAuthority(UserDetails.PERMISO_CREAR_TORNEO)
                .requestMatchers(HttpMethod.POST, "/torneo/nuevo").hasAuthority(UserDetails.PERMISO_CREAR_TORNEO)
                .requestMatchers(HttpMethod.GET, "/organizacion/*").hasAuthority(Rol.ORGANIZADOR.autoridad())
                .requestMatchers(HttpMethod.POST, "/organizacion/*/equipos",
                        "/organizacion/*/equipos/*/eliminar",
                        "/organizacion/*/grupos", "/organizacion/*/arbitros",
                        "/organizacion/*/arbitros/*/quitar",
                        "/organizacion/*/inscripciones/cerrar", "/organizacion/*/calendario/confirmar",
                        "/organizacion/*/calendario/cruces",
                        "/organizacion/*/calendario/jornadas/*",
                        "/organizacion/*/calendario/partidos/*").hasAuthority(Rol.ORGANIZADOR.autoridad())
                .requestMatchers(HttpMethod.GET, "/arbitraje/*").hasAuthority(Rol.ARBITRO.autoridad())
                .requestMatchers(HttpMethod.GET, "/equipos/*").hasAuthority(Rol.RESPONSABLE.autoridad())
                .requestMatchers(HttpMethod.POST, "/equipos/*/fichas", "/equipos/*/fichas/*/eliminar",
                        "/equipos/*/capitan").hasAuthority(Rol.RESPONSABLE.autoridad())
                .requestMatchers("/organizacion/**", "/arbitraje/**", "/equipos/**",
                        "/mi-area/**", "/torneo/**", "/WEB-INF/**", "/META-INF/**").denyAll()
                .requestMatchers(HttpMethod.GET, "/**").permitAll()
                .anyRequest().denyAll()
        ).formLogin(formulario -> formulario
                .loginPage("/login")
                .usernameParameter("correo")
                .defaultSuccessUrl("/mi-area")
                .permitAll()
        ).logout(salida -> salida
                .logoutSuccessUrl("/")
                .permitAll()
        ).build();
    }
}
