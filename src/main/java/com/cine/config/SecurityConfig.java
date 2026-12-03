package com.cine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final LoginExitosoHandler loginExitosoHandler;

    public SecurityConfig(LoginExitosoHandler loginExitosoHandler) {
        this.loginExitosoHandler = loginExitosoHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Páginas públicas
                .requestMatchers("/", "/cartelera", "/cartelera/**", "/contacto",
                        "/registro", "/login", "/css/**", "/img/**", "/favicon.ico", "/error").permitAll()
                // Solo administración
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Solo clientes
                .requestMatchers("/reservas/**").hasRole("USUARIO")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(loginExitosoHandler)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?salir")
                .permitAll());
        return http.build();
    }
}
