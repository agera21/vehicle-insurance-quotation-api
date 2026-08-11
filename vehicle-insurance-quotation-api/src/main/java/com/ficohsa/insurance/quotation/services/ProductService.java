package com.ficohsa.insurance.quotation.services;

import com.ficohsa.insurance.quotation.entities.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    //Consulta los productos activos de forma paginada
    Page<Product> findAllActive(Pageable pageable);
}