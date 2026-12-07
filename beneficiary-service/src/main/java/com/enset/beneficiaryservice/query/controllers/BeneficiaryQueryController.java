package com.enset.beneficiaryservice.query.controllers;

import com.enset.beneficiaryservice.commonapi.exceptions.BeneficiaryNotFoundException;
import com.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByRibQuery;
import com.enset.beneficiaryservice.query.entities.Beneficiary;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryExecutionException;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/queries/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Beneficiary>> getAllBeneficiaries() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiary.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> getBeneficiaryById(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        );
    }

    @GetMapping("/rib/{rib}")
    public CompletableFuture<Beneficiary> getBeneficiaryByRib(@PathVariable String rib) {
        return queryGateway.query(
                new GetBeneficiaryByRibQuery(rib),
                ResponseTypes.instanceOf(Beneficiary.class)
        );
    }

    @ExceptionHandler({BeneficiaryNotFoundException.class, QueryExecutionException.class})
    public ResponseEntity<Map<String, String>> handleNotFound(Exception ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Beneficiaire introuvable"));
    }
}
