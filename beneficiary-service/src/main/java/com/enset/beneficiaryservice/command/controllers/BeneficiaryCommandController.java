package com.enset.beneficiaryservice.command.controllers;

import com.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.dtos.CreateBeneficiaryRequestDTO;
import com.enset.beneficiaryservice.commonapi.exceptions.InvalidRibException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/commands/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<ResponseEntity<Map<String, String>>> createBeneficiary(
            @Valid @RequestBody CreateBeneficiaryRequestDTO request) {
        String id = UUID.randomUUID().toString();
        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(
                id,
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getType()
        );
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of("id", id, "message", "Beneficiaire cree avec succes")));
    }

    @ExceptionHandler({InvalidRibException.class, IllegalArgumentException.class, CommandExecutionException.class})
    public ResponseEntity<Map<String, String>> handleBusinessException(Exception ex) {
        String message = ex.getMessage();
        if (ex instanceof CommandExecutionException && ex.getCause() != null) {
            message = ex.getCause().getMessage();
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", message != null ? message : "Erreur de validation"));
    }
}
