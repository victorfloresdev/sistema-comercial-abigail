package com.comercialabigail.config;

import com.comercialabigail.servicio.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de Spring Security por roles (RF01, RNF05).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(AuthService authService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(authService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/img/**", "/uploads/**", "/login").permitAll()
                .requestMatchers("/usuarios/**", "/proveedores/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/reportes/rotacion", "/reportes/exportar").hasRole("ADMINISTRADOR")
                .requestMatchers("/reportes/**").hasAnyRole("ADMINISTRADOR", "CAJERO")
                .requestMatchers("/inventario/ajustar").hasAnyRole("ADMINISTRADOR", "ALMACEN")
                .requestMatchers("/inventario/**").hasAnyRole("ADMINISTRADOR", "ALMACEN", "VENDEDOR")
                .requestMatchers("/productos/**").hasAnyRole("ADMINISTRADOR", "ALMACEN")
                .requestMatchers("/clientes/**", "/pos/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                .requestMatchers("/caja/**").hasAnyRole("ADMINISTRADOR", "CAJERO")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/menu", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado")
            );
        return http.build();
    }
}
