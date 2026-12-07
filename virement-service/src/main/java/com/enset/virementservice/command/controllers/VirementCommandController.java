package com.enset.virementservice.command.controllers;

import com.enset.virementservice.commonapi.commands.CreateVirementCommand;
import com.enset.virementservice.commonapi.commands.UpdateVirementStatusCommand;
import com.enset.virementservice.commonapi.dtos.CreateVirementRequestDTO;
import com.enset.virementservice.commonapi.dtos.UpdateVirementStatusRequestDTO;
import com.enset.virementservice.commonapi.exceptions.InsufficientBalanceException;
import com.enset.virementservice.commonapi.exceptions.InvalidAmountException;
import com.enset.virementservice.commonapi.exceptions.InvalidStateTransitionException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/commands/virements")
@RequiredArgsConstructor
public class VirementCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<ResponseEntity<Map<String, String>>> createVirement(
            @Valid @RequestBody CreateVirementRequestDTO request) {
        String id = UUID.randomUUID().toString();
        CreateVirementCommand command = new CreateVirementCommand(
                id,
                request.getBeneficiaryId(),
                request.getSourceAccountRib(),
                request.getAmount(),
                request.getDescription(),
                LocalDateTime.now(),
                request.getType()
        );
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of("id", id, "status", "PENDING", "message", "Virement cree avec succes")));
    }

    @PatchMapping("/{id}/status")
    public CompletableFuture<ResponseEntity<Map<String, String>>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateVirementStatusRequestDTO request) {
        UpdateVirementStatusCommand command = new UpdateVirementStatusCommand(id, request.getStatus());
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.ok(
                        Map.of("id", id, "status", request.getStatus().name(), "message", "Statut mis a jour")));
    }

    @ExceptionHandler({
            InvalidAmountException.class,
            InsufficientBalanceException.class,
            InvalidStateTransitionException.class,
            IllegalArgumentException.class,
            CommandExecutionException.class
    })
    public ResponseEntity<Map<String, String>> handleBusinessException(Exception ex) {
        String message = ex.getMessage();
        if (ex instanceof CommandExecutionException && ex.getCause() != null) {
            message = ex.getCause().getMessage();
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", message != null ? message : "Erreur de validation"));
    }
}
