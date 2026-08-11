package com.ficohsa.insurance.quotation.services.impl;

import com.ficohsa.insurance.quotation.entities.User;
import com.ficohsa.insurance.quotation.repositories.UserRepository;
import com.ficohsa.insurance.quotation.services.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    //Crea el usuario, valida duplicados y almacena la contraseña encriptada
    @Override
    @Transactional
    public User createUser(User user) {

        String username = user.getUsername().trim();
        String identification = user.getIdentification().trim();

        //Valida que el nombre de usuario no exista
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya se encuentra registrado"
            );
        }

        //Valida que la identificación no exista
        if (userRepository.existsByIdentification(identification)) {
            throw new IllegalArgumentException(
                    "El número de identificación ya se encuentra registrado"
            );
        }

        //Se fuerza que siempre sea un usuario nuevo y activo
        user.setId(null);
        user.setActive(true);

        //Normaliza los datos antes de guardarlos
        user.setUsername(username);
        user.setIdentification(identification);
        user.setFullName(user.getFullName().trim());

        //La contraseña nunca se guarda en texto plano
        user.setPasswordHash(
                passwordEncoder.encode(user.getPasswordHash())
        );

        return userRepository.save(user);
    }
}