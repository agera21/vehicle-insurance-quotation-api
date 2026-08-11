package com.ficohsa.insurance.quotation.security;

import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.stereotype.Component;

import lombok.Getter;

/*
 * Carga la configuración utilizada por JWT.
 * La llave privada firma los tokens y la llave pública valida su firma.
 */
@Component
@Getter
public class TokenJwtConfig {

    public static final String PREFIX_TOKEN = "Bearer ";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String CONTENT_TYPE = "application/json";

    private final long expirationHours;
    private final String issuer;
    private final RSAPrivateKey privateKey;
    private final RSAPublicKey publicKey;

    //Carga las propiedades y las llaves RSA al iniciar la aplicación
    public TokenJwtConfig(
            @Value("${jwt.expiration-hours}") long expirationHours,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.private-key}") Resource privateKeyResource,
            @Value("${jwt.public-key}") Resource publicKeyResource) {

        this.expirationHours = expirationHours;
        this.issuer = issuer;

        try (InputStream privateInput = privateKeyResource.getInputStream();
             InputStream publicInput = publicKeyResource.getInputStream()) {

            this.privateKey =
                    RsaKeyConverters.pkcs8().convert(privateInput);

            this.publicKey =
                    RsaKeyConverters.x509().convert(publicInput);

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Error al cargar las llaves JWT",
                    ex
            );
        }
    }

    //Convierte las horas configuradas del token a milisegundos
    public long getExpirationTimeMillis() {
        return expirationHours * 60 * 60 * 1000L;
    }
}