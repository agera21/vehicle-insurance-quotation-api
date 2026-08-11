package com.ficohsa.insurance.quotation.services.impl;

import java.time.Year;
import java.util.UUID;

import com.ficohsa.insurance.quotation.entities.Product;
import com.ficohsa.insurance.quotation.entities.Quotation;
import com.ficohsa.insurance.quotation.entities.User;
import com.ficohsa.insurance.quotation.models.QuotationRequest;
import com.ficohsa.insurance.quotation.models.enums.QuotationStatus;
import com.ficohsa.insurance.quotation.repositories.ProductRepository;
import com.ficohsa.insurance.quotation.repositories.QuotationRepository;
import com.ficohsa.insurance.quotation.repositories.UserRepository;
import com.ficohsa.insurance.quotation.services.QuotationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuotationServiceImpl implements QuotationService {

    private final QuotationRepository quotationRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    //Crea una cotización asociando el usuario autenticado y el producto seleccionado
    @Override
    @Transactional
    public Quotation createQuotation(
            QuotationRequest request,
            String username) {

        //Obtiene el usuario autenticado y valida que continúe activo
        User user = userRepository
                .findByUsernameAndActiveTrue(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado o inactivo"
                        )
                );

        //Valida que el producto exista y se encuentre activo
        Product product = productRepository
                .findByIdAndActiveTrue(request.getProductId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Producto no encontrado o inactivo"
                        )
                );

        //No permite cotizar vehículos con un año mayor al siguiente año
        if (request.getVehicleYear() > Year.now().getValue() + 1) {
            throw new IllegalArgumentException(
                    "El año del vehículo no es válido"
            );
        }

        Quotation quotation = new Quotation();

        //Genera un código único de referencia para la cotización
        quotation.setReferenceCode(
                "QUO-" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase()
        );

        quotation.setUser(user);
        quotation.setProduct(product);
        quotation.setVehicleYear(request.getVehicleYear());
        quotation.setVehicleBrand(request.getVehicleBrand().trim());
        quotation.setVehicleModel(request.getVehicleModel().trim());
        quotation.setVehicleValue(request.getVehicleValue());

        //El precio inicial de la cotización corresponde al precio mínimo del producto
        quotation.setQuotedPrice(product.getMinPrice());

        //Toda cotización nueva inicia en estado CREATED
        quotation.setStatus(QuotationStatus.CREATED);

        return quotationRepository.save(quotation);
    }
}