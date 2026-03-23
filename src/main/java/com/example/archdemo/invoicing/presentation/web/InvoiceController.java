package com.example.archdemo.invoicing.presentation.web;

import com.example.archdemo.invoicing.application.createinvoice.CreateInvoiceCommand;
import com.example.archdemo.invoicing.application.createinvoice.CreateInvoiceUseCase;
import com.example.archdemo.invoicing.application.getinvoice.GetInvoiceQuery;
import com.example.archdemo.invoicing.application.getinvoice.GetInvoiceUseCase;
import com.example.archdemo.invoicing.presentation.web.createinvoice.CreateInvoiceRequest;
import com.example.archdemo.invoicing.presentation.web.createinvoice.CreateInvoiceResponse;
import com.example.archdemo.invoicing.presentation.web.getinvoice.InvoiceResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/invoices")
class InvoiceController {

    private final CreateInvoiceUseCase createInvoiceUseCase;
    private final GetInvoiceUseCase getInvoiceUseCase;

    InvoiceController(CreateInvoiceUseCase createInvoiceUseCase, GetInvoiceUseCase getInvoiceUseCase) {
        this.createInvoiceUseCase = createInvoiceUseCase;
        this.getInvoiceUseCase = getInvoiceUseCase;
    }

    @PostMapping
    ResponseEntity<CreateInvoiceResponse> createInvoice(@RequestBody CreateInvoiceRequest request) {
        var invoiceId = createInvoiceUseCase.execute(new CreateInvoiceCommand(request.projectId()));
        return ResponseEntity
                .created(URI.create("/api/invoices/" + invoiceId))
                .body(new CreateInvoiceResponse(invoiceId));
    }

    @GetMapping("/{invoiceId}")
    ResponseEntity<InvoiceResponse> getInvoice(@PathVariable UUID invoiceId) {
        var summary = getInvoiceUseCase.execute(new GetInvoiceQuery(invoiceId));
        return ResponseEntity.ok(InvoiceResponse.from(summary));
    }
}
