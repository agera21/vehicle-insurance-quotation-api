package com.ficohsa.insurance.quotation.exceptions;

/*
 * Excepción utilizada cuando una solicitud no puede ser autenticada
 * o cuando el token no corresponde a un usuario válido.
 */
public class UnauthorizedException extends RuntimeException {

    //Crea la excepción con el mensaje que será enviado al handler
    public UnauthorizedException(String message) {
        super(message);
    }
}