package com.ficohsa.insurance.quotation.controllers;

import com.ficohsa.insurance.quotation.entities.User;
import com.ficohsa.insurance.quotation.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    //Crea un nuevo usuario y valida los campos recibidos mediante @Valid
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(user));
    }
}