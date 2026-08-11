package com.ficohsa.insurance.quotation.handlers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.ficohsa.insurance.quotation.exceptions.UnauthorizedException;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

/*
 * Maneja las excepciones de la API y devuelve los errores
 * utilizando una estructura JSON uniforme.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    //Captura errores generados por validaciones de negocio
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Solicitud inválida",
                ex.getMessage()
        );
    }

    //Captura las validaciones fallidas generadas por @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validación fallida");
        response.put(
                "message",
                "Uno o más campos contienen valores inválidos"
        );
        response.put("errors", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    //Captura cuando el JSON enviado está incompleto o mal formado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleJsonError(
            HttpMessageNotReadableException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Solicitud inválida",
                "El JSON enviado es inválido o está mal formado"
        );
    }

    //Captura parámetros con tipos inválidos, por ejemplo page=abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleParameterError(
            MethodArgumentTypeMismatchException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Solicitud inválida",
                "Uno de los parámetros enviados contiene un valor inválido"
        );
    }

    //Captura errores de autenticación
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(
            UnauthorizedException ex) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "No autorizado",
                ex.getMessage()
        );
    }

    //Captura específicamente cuando un JWT ya venció
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Map<String, Object>> handleExpiredJwt(
            ExpiredJwtException ex) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Token expirado",
                "El token JWT ha expirado"
        );
    }

    //Captura tokens modificados, incorrectos o con firma inválida
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidJwt(
            JwtException ex) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Token inválido",
                "El token JWT no es válido"
        );
    }

    //Captura cuando el usuario está autenticado pero no tiene acceso
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException ex) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Acceso denegado",
                "No tiene permisos para acceder a este recurso"
        );
    }

    //Captura URLs que no existen en la aplicación
    @ExceptionHandler({
            NoResourceFoundException.class,
            NoHandlerFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleNotFound(
            Exception ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                "La URL solicitada no existe"
        );
    }

    //Captura cuando se usa GET, POST, PUT, etc. en un endpoint que no lo admite
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex) {

        return buildResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método no permitido",
                "El método HTTP utilizado no está permitido para este endpoint"
        );
    }

    //Captura cualquier error que no haya sido controlado anteriormente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(
            Exception ex) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno",
                "Ocurrió un error interno al procesar la solicitud"
        );
    }

    //Construye la estructura estándar utilizada para las respuestas de error
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String error,
            String message) {

        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", error);
        response.put("message", message);

        return ResponseEntity
                .status(status)
                .body(response);
    }
}