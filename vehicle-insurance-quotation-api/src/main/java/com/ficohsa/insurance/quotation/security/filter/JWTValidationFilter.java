package com.ficohsa.insurance.quotation.security.filter;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.ficohsa.insurance.quotation.entities.User;
import com.ficohsa.insurance.quotation.exceptions.UnauthorizedException;
import com.ficohsa.insurance.quotation.repositories.UserRepository;
import com.ficohsa.insurance.quotation.security.TokenJwtConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * Valida el JWT enviado en el header Authorization.
 * Verifica la firma utilizando la llave pública, la expiración,
 * el issuer y que el usuario del token continúe activo.
 */
public class JWTValidationFilter extends BasicAuthenticationFilter {

    private final TokenJwtConfig tokenJwtConfig;
    private final UserRepository userRepository;
    private final HandlerExceptionResolver exceptionResolver;

    public JWTValidationFilter(
            AuthenticationManager authenticationManager,
            TokenJwtConfig tokenJwtConfig,
            UserRepository userRepository,
            HandlerExceptionResolver exceptionResolver) {

        super(authenticationManager);

        this.tokenJwtConfig = tokenJwtConfig;
        this.userRepository = userRepository;
        this.exceptionResolver = exceptionResolver;
    }

    //Valida el token antes de permitir el acceso a los endpoints protegidos
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        String header = request.getHeader(
                TokenJwtConfig.HEADER_AUTHORIZATION
        );

        //Si no viene token se continúa y Spring Security decidirá si la URL requiere autenticación
        if (header == null ||
                !header.startsWith(TokenJwtConfig.PREFIX_TOKEN)) {

            chain.doFilter(request, response);
            return;
        }

        try {

            //Obtiene únicamente el JWT eliminando el prefijo Bearer
            String token = header.substring(
                    TokenJwtConfig.PREFIX_TOKEN.length()
            );

            //Valida firma, issuer y expiración utilizando la llave pública
            Claims claims = Jwts.parser()
                    .verifyWith(tokenJwtConfig.getPublicKey())
                    .requireIssuer(tokenJwtConfig.getIssuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();

            if (username == null || username.isBlank()) {
                throw new UnauthorizedException(
                        "El token no contiene un usuario válido"
                );
            }

            //Valida que el usuario contenido en el JWT todavía se encuentre activo
            User user = userRepository
                    .findByUsernameAndActiveTrue(username)
                    .orElseThrow(() ->
                            new UnauthorizedException(
                                    "El usuario asociado al token no existe o está inactivo"
                            )
                    );

            //Registra el usuario autenticado dentro del contexto de Spring Security
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            null,
                            Collections.emptyList()
                    )
            );

            chain.doFilter(request, response);

        } catch (ExpiredJwtException ex) {

            //Envía específicamente los JWT expirados al handler
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    ex
            );

        } catch (JwtException | UnauthorizedException ex) {

            //Envía tokens inválidos o usuarios no autorizados al handler
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    ex
            );

        } catch (Exception ex) {

            //Evita devolver una respuesta diferente si ocurre un error inesperado en el filtro
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    ex
            );
        }
    }
}