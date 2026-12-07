package com.project.transfer.controllers;

import com.project.transfer.commands.ChangeTransferStatus;
import com.project.transfer.commands.CreateTransfer;
import com.project.transfer.dto.TransferRequest;
import com.project.transfer.dto.TransferStatusRequest;
import com.project.transfer.entities.Transfer;
import com.project.transfer.repositories.TransferRepository;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;
    private final TransferRepository repository;

    public TransferController(CommandGateway commandGateway, EventStore eventStore, TransferRepository repository) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody TransferRequest request) {
        UUID id = UUID.randomUUID();
        commandGateway.sendAndWait(new CreateTransfer(
                id, request.beneficiaryId(), request.sourceRib(), request.amount(),
                request.description(), Instant.now(), request.type()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @GetMapping
    public List<Transfer> findAll() {
        return repository.findAll(Sort.by("date", "id"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transfer> findById(@PathVariable UUID id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProblemDetail> changeStatus(
            @PathVariable UUID id, @Valid @RequestBody TransferStatusRequest request) {
        if (!eventStore.readEvents(id.toString()).hasNext()) {
            return ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                    HttpStatus.NOT_FOUND, "Virement introuvable.")).build();
        }
        try {
            commandGateway.sendAndWait(new ChangeTransferStatus(id, request.status()));
            return ResponseEntity.noContent().build();
        } catch (CommandExecutionException exception) {
            String reason = exception.<String>getDetails().orElseThrow(() -> exception);
            return ResponseEntity.of(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, reason)).build();
        }
    }


    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail onCommandFailure(CommandExecutionException exception) {
        return exception.<String>getDetails()
                .map(detail -> ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail))
                .orElseGet(() -> ProblemDetail.forStatusAndDetail(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Échec de la commande de virement."));
    }
}
