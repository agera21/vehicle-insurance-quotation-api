package com.ficohsa.insurance.quotation.controllers;

import com.ficohsa.insurance.quotation.entities.Quotation;
import com.ficohsa.insurance.quotation.models.QuotationRequest;
import com.ficohsa.insurance.quotation.services.QuotationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/quotations")
@RequiredArgsConstructor
public class QuotationController {

    private final QuotationService quotationService;

    //Crea una cotización utilizando los datos enviados y el usuario autenticado por JWT
    @PostMapping
    public ResponseEntity<Quotation> createQuotation(
            @Valid @RequestBody QuotationRequest request,
            Authentication authentication) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(quotationService.createQuotation(
                        request,
                        authentication.getName()
                ));
    }
}