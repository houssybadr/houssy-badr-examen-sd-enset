package com.project.beneficiary.controllers;

import com.project.beneficiary.commands.CreateBeneficiary;
import com.project.beneficiary.dto.BeneficiaryRequest;
import com.project.beneficiary.entities.Beneficiary;
import com.project.beneficiary.repositories.BeneficiaryRepository;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {
    private final CommandGateway commandGateway;
    private final BeneficiaryRepository repository;

    public BeneficiaryController(CommandGateway commandGateway, BeneficiaryRepository repository) {
        this.commandGateway = commandGateway;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody BeneficiaryRequest request) {
        UUID id = UUID.randomUUID();
        commandGateway.sendAndWait(new CreateBeneficiary(
                id, request.nom(), request.prenom(), request.rib(), request.type()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @GetMapping
    public List<Beneficiary> findAll() {
        return repository.findAll(Sort.by("nom", "prenom", "id"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficiary> findById(@PathVariable UUID id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail onCommandFailure(CommandExecutionException exception) {
        if (exception.getDetails().filter("INVALID_RIB"::equals).isPresent()) {
            return ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST, "Le RIB doit contenir 24 chiffres et une clé valide.");
        }
        if (exception.getDetails().filter("INVALID_BENEFICIARY"::equals).isPresent()) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Bénéficiaire incomplet.");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Échec de la création.");
    }
}
