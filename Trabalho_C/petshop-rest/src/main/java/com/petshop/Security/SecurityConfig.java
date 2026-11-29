package com.petshop.Security;

import com.petshop.DAO.UsuarioDAO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,
                        UsuarioDAO usuarioDAO) throws Exception {
                http
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/auth/login", "/error").permitAll()
                                                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs.yaml")
                                                .permitAll() 
                                                .requestMatchers(HttpMethod.GET, "/pets/**", "/tutores/**").permitAll()
                                                .anyRequest().hasRole("ADMIN"))
                                
                                .exceptionHandling(ex -> ex.authenticationEntryPoint((req, res, e) -> res.sendError(401,
                                                "Faça login em /auth/login e envie o token no cabeçalho Authorization")))
                                .addFilterBefore(new JwtFilter(jwtService, usuarioDAO),
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}
