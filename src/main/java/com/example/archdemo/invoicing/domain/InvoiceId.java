package com.example.archdemo.invoicing.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record InvoiceId(UUID value) {

    public InvoiceId {
        if (value == null) {
            throw new IllegalArgumentException("InvoiceId must not be null");
        }
    }
}
