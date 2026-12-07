package com.project.transfer.controllers;

import com.project.transfer.commands.CreateTransfer;
import com.project.transfer.dto.TransferRequest;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final CommandGateway commandGateway;

    public TransferController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody TransferRequest request) {
        UUID id = UUID.randomUUID();
        commandGateway.sendAndWait(new CreateTransfer(
                id, request.beneficiaryId(), request.sourceRib(), request.amount(),
                request.description(), Instant.now(), request.type()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail onCommandFailure(CommandExecutionException exception) {
        return exception.<String>getDetails()
                .map(detail -> ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail))
                .orElseGet(() -> ProblemDetail.forStatusAndDetail(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Échec de la création du virement."));
    }
}
