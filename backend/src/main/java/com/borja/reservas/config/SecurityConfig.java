package com.borja.reservas.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
            http.authorizeHttpRequests(
                    autorizacion -> autorizacion
                            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                            .requestMatchers(
                                    HttpMethod.GET,
                                    "/api/saludo",
                                    "/api/disciplinas",
                                    "/api/disciplinas/*",
                                    "/api/clases"
                            ).permitAll()
                            .requestMatchers(
                                    HttpMethod.POST,
                                    "/api/usuarios"
                            ).hasRole("ADMIN")
                            .requestMatchers(
                                    HttpMethod.GET,
                                    "/api/csrf",
                                    "/api/auth/me"
                            ).authenticated()
                            .anyRequest().denyAll()
            ).httpBasic(withDefaults());

            return http.build();

    }

}
