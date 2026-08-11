package com.ficohsa.insurance.quotation.security;

import com.ficohsa.insurance.quotation.exceptions.UnauthorizedException;
import com.ficohsa.insurance.quotation.repositories.UserRepository;
import com.ficohsa.insurance.quotation.security.filter.JWTAuthenticatorFilter;
import com.ficohsa.insurance.quotation.security.filter.JWTValidationFilter;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

/*
 * Configura la seguridad general de la API.
 * Define los endpoints públicos, los endpoints protegidos,
 * la autenticación JWT y el manejo de errores de seguridad.
 */
@Configuration
@RequiredArgsConstructor
public class SpringSecurityConfig {

    private final AuthenticationConfiguration authenticationConfiguration;
    private final UserRepository userRepository;
    private final TokenJwtConfig tokenJwtConfig;
    private final HandlerExceptionResolver handlerExceptionResolver;

    //Obtiene el AuthenticationManager utilizado para validar usuario y contraseña
    @Bean
    public AuthenticationManager authenticationManager()
            throws Exception {

        return authenticationConfiguration
                .getAuthenticationManager();
    }

    //Define BCrypt para almacenar y validar las contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    //Configura las reglas de acceso y agrega los filtros JWT
    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http)
            throws Exception {

        AuthenticationManager authManager =
                authenticationManager();

        //Filtro encargado de autenticar y generar el JWT
        JWTAuthenticatorFilter jwtAuthenticatorFilter =
                new JWTAuthenticatorFilter(
                        authManager,
                        userRepository,
                        tokenJwtConfig,
                        handlerExceptionResolver
                );

        //Define el endpoint utilizado para iniciar sesión
        jwtAuthenticatorFilter.setFilterProcessesUrl(
                "/auth/verify"
        );

        //Filtro encargado de validar los JWT recibidos
        JWTValidationFilter jwtValidationFilter =
                new JWTValidationFilter(
                        authManager,
                        tokenJwtConfig,
                        userRepository,
                        handlerExceptionResolver
                );

        return http
                .csrf(csrf -> csrf.disable())

                //La API no mantiene sesiones porque utiliza JWT
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                //Define qué endpoints son públicos y cuáles requieren JWT
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST,
                                "/users",
                                "/auth/verify"
                        ).permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/products/**"
                        ).authenticated()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/quotations/**"
                        ).authenticated()
                        .anyRequest().authenticated()
                )

                //Maneja solicitudes que requieren JWT pero no tienen uno válido
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        handlerExceptionResolver.resolveException(
                                                request,
                                                response,
                                                null,
                                                new UnauthorizedException(
                                                        "Token de acceso requerido"
                                                )
                                        )
                        )

                        //Envía también los errores 403 al GlobalExceptionHandler
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        handlerExceptionResolver.resolveException(
                                                request,
                                                response,
                                                null,
                                                accessDeniedException
                                        )
                        )
                )

                .addFilter(jwtAuthenticatorFilter)
                .addFilter(jwtValidationFilter)

                .build();
    }
}