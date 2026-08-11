package com.ficohsa.insurance.quotation.security.filter;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.ficohsa.insurance.quotation.entities.User;
import com.ficohsa.insurance.quotation.exceptions.UnauthorizedException;
import com.ficohsa.insurance.quotation.repositories.UserRepository;
import com.ficohsa.insurance.quotation.security.TokenJwtConfig;

import io.jsonwebtoken.Jwts;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tools.jackson.databind.ObjectMapper;

/*
 * Procesa el endpoint /auth/verify.
 * Recibe usuario y contraseña, permite que Spring Security valide
 * las credenciales y genera un JWT firmado con la llave privada.
 */
public class JWTAuthenticatorFilter
        extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TokenJwtConfig tokenJwtConfig;
    private final HandlerExceptionResolver exceptionResolver;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JWTAuthenticatorFilter(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            TokenJwtConfig tokenJwtConfig,
            HandlerExceptionResolver exceptionResolver) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tokenJwtConfig = tokenJwtConfig;
        this.exceptionResolver = exceptionResolver;
    }

    //Lee las credenciales recibidas y solicita a Spring Security validarlas
    @Override
    public Authentication attemptAuthentication(
            HttpServletRequest request,
            HttpServletResponse response)
            throws AuthenticationException {

        Map<String, String> data;

        try {

            //Convierte el JSON recibido en un Map
            data = objectMapper.readValue(
                    request.getInputStream(),
                    Map.class
            );

        } catch (Exception ex) {

            //Captura cuando el JSON viene mal formado
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    new IllegalArgumentException(
                            "El JSON enviado es inválido o está mal formado"
                    )
            );

            return null;
        }

        String username = data.get("username");
        String password = data.get("password");

        //Valida los campos requeridos para realizar la autenticación
        if (username == null ||
                username.isBlank() ||
                password == null ||
                password.isBlank()) {

            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    new IllegalArgumentException(
                            "El usuario y la contraseña son obligatorios"
                    )
            );

            return null;
        }

        //Envía las credenciales al AuthenticationManager
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username.trim(),
                        password
                )
        );
    }

    //Se ejecuta cuando las credenciales son correctas y genera el JWT
    @Override
    protected void successfulAuthentication(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain,
            Authentication authResult)
            throws IOException, ServletException {

        try {

            //Obtiene la información completa del usuario autenticado
            User user = userRepository
                    .findByUsernameAndActiveTrue(authResult.getName())
                    .orElseThrow(() ->
                            new UnauthorizedException(
                                    "Usuario no encontrado o inactivo"
                            )
                    );

            Date expiration = new Date(
                    System.currentTimeMillis()
                            + tokenJwtConfig.getExpirationTimeMillis()
            );

            //Genera y firma el JWT utilizando la llave privada RSA
            String token = Jwts.builder()
                    .subject(user.getUsername())
                    .issuer(tokenJwtConfig.getIssuer())
                    .issuedAt(new Date())
                    .expiration(expiration)
                    .claim("userId", user.getId())
                    .claim("fullName", user.getFullName())
                    .signWith(
                            tokenJwtConfig.getPrivateKey(),
                            Jwts.SIG.RS256
                    )
                    .compact();

            //Envía también el token en el header Authorization
            response.addHeader(
                    TokenJwtConfig.HEADER_AUTHORIZATION,
                    TokenJwtConfig.PREFIX_TOKEN + token
            );

            response.setContentType(TokenJwtConfig.CONTENT_TYPE);
            response.setCharacterEncoding("UTF-8");

            Map<String, Object> responseBody = new HashMap<>();

            responseBody.put("valid", true);
            responseBody.put("token", token);
            responseBody.put("tokenType", "Bearer");
            responseBody.put(
                    "expiresInHours",
                    tokenJwtConfig.getExpirationHours()
            );
            responseBody.put("userId", user.getId());
            responseBody.put("username", user.getUsername());
            responseBody.put("fullName", user.getFullName());

            //Devuelve los datos de autenticación en formato JSON
            objectMapper.writeValue(
                    response.getWriter(),
                    responseBody
            );

        } catch (Exception ex) {

            //Envía cualquier error generado durante la creación del token al handler
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    ex
            );
        }
    }

    //Se ejecuta cuando el usuario o contraseña no coinciden
    @Override
    protected void unsuccessfulAuthentication(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException failed)
            throws IOException, ServletException {

        exceptionResolver.resolveException(
                request,
                response,
                null,
                new UnauthorizedException(
                        "Usuario o contraseña incorrectos"
                )
        );
    }
}