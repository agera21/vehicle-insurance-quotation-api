package com.ficohsa.insurance.quotation.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.ficohsa.insurance.quotation.entities.User;

public interface UserRepository extends CrudRepository<User, Long> {

    //Busca un usuario activo por su nombre de usuario
    Optional<User> findByUsernameAndActiveTrue(String username);

    //Valida si ya existe un nombre de usuario
    boolean existsByUsername(String username);

    //Valida si ya existe una identificación
    boolean existsByIdentification(String identification);
}