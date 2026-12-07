package com.enset.virementservice.query.controllers;

import com.enset.virementservice.commonapi.exceptions.VirementNotFoundException;
import com.enset.virementservice.commonapi.queries.GetAllVirementsQuery;
import com.enset.virementservice.commonapi.queries.GetVirementByIdQuery;
import com.enset.virementservice.commonapi.queries.GetVirementsByBeneficiaryQuery;
import com.enset.virementservice.query.entities.Virement;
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
@RequestMapping("/api/queries/virements")
@RequiredArgsConstructor
public class VirementQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Virement>> getAllVirements() {
        return queryGateway.query(
                new GetAllVirementsQuery(),
                ResponseTypes.multipleInstancesOf(Virement.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Virement> getVirementById(@PathVariable String id) {
        return queryGateway.query(
                new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)
        );
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Virement>> getVirementsByBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(
                new GetVirementsByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Virement.class)
        );
    }

    @ExceptionHandler({VirementNotFoundException.class, QueryExecutionException.class})
    public ResponseEntity<Map<String, String>> handleNotFound(Exception ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Virement introuvable"));
    }
}
