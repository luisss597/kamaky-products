/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kamaky;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(requests -> requests
                .requestMatchers(
                        "/", "/login", "/registro/**",
                        "/css/**", "/js/**", "/images/**", "/imagenes/**",
                        "/webjars/**", "/error",
                        "/producto/catalogo",
                        "/promocion/vigentes",
                        "/contacto",
                        "/informacionNegocio/quienesSomos",
                        "/carrito/**"
                ).permitAll()

                .requestMatchers(
                        "/admin/**",
                        "/producto/**",
                        "/categoria/**",
                        "/promocion/**",
                        "/pedido/listado/**",
                        "/pedido/admin/**",
                        "/pedido/estado",
                        "/solicitud/listado",
                        "/informacionNegocio/**"
                ).hasRole("ADMIN")

                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acceso_denegado")
        );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
