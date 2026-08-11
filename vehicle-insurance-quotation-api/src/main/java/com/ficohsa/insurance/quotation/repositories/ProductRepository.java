package com.ficohsa.insurance.quotation.repositories;

import java.util.Optional;

import com.ficohsa.insurance.quotation.entities.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface ProductRepository
        extends CrudRepository<Product, Long>,
                PagingAndSortingRepository<Product, Long> {

    //Consulta los productos activos de forma paginada
    Page<Product> findByActiveTrue(Pageable pageable);

    //Busca un producto activo por su identificador
    Optional<Product> findByIdAndActiveTrue(Long id);
}