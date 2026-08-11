package com.ficohsa.insurance.quotation.services;

import com.ficohsa.insurance.quotation.entities.User;

public interface UserService {

    //Crea un nuevo usuario en el sistema
    User createUser(User user);
}