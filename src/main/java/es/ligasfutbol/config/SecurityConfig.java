package es.ligasfutbol.config;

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
                        && ruta.startsWith("/WEB-INF/jsp/fragmentos/")).permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/css/app.css").permitAll()
                .requestMatchers(HttpMethod.GET, "/mi-area").authenticated()
                .requestMatchers(HttpMethod.GET, "/privado/organizacion/*").hasRole("ORGANIZADOR")
                .requestMatchers(HttpMethod.GET, "/privado/arbitraje/*").hasRole("ARBITRO")
                .requestMatchers(HttpMethod.GET, "/privado/equipos/*").hasRole("RESPONSABLE")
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
