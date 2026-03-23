package com.example.archdemo.invoicing.application.port;

import com.example.archdemo.invoicing.domain.Invoice;
import com.example.archdemo.invoicing.domain.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

@org.jmolecules.ddd.annotation.Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    List<Invoice> findByProjectIdAndStatus(UUID projectId, InvoiceStatus status);
}
