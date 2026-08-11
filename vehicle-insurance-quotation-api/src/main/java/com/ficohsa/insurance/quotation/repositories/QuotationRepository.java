package com.ficohsa.insurance.quotation.repositories;

import com.ficohsa.insurance.quotation.entities.Quotation;

import org.springframework.data.repository.CrudRepository;

public interface QuotationRepository extends CrudRepository<Quotation, Long> {
}