package com.ficohsa.insurance.quotation.services;

import com.ficohsa.insurance.quotation.entities.Quotation;
import com.ficohsa.insurance.quotation.models.QuotationRequest;

public interface QuotationService {

    //Crea una nueva cotización para el usuario autenticado
    Quotation createQuotation(
            QuotationRequest request,
            String username
    );
}