package com.ficohsa.insurance.quotation.controllers;

import com.ficohsa.insurance.quotation.entities.Product;
import com.ficohsa.insurance.quotation.services.ProductService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<PagedModel<Product>> getProducts(
            @PageableDefault(page = 0, size = 10, sort = "name")
            Pageable pageable) {

        //Obtiene los productos activos de forma paginada
        Page<Product> products = productService.findAllActive(pageable);

        //Convierte el Page a una respuesta más limpia
        return ResponseEntity.ok(
                new PagedModel<>(products)
        );
    }
}