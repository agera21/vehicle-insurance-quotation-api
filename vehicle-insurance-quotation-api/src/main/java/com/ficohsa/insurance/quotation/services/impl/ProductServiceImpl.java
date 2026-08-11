package com.ficohsa.insurance.quotation.services.impl;

import com.ficohsa.insurance.quotation.entities.Product;
import com.ficohsa.insurance.quotation.repositories.ProductRepository;
import com.ficohsa.insurance.quotation.services.ProductService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    //Consulta únicamente los productos que se encuentren activos
    @Override
    @Transactional(readOnly = true)
    public Page<Product> findAllActive(Pageable pageable) {

        return productRepository.findByActiveTrue(pageable);
    }
}