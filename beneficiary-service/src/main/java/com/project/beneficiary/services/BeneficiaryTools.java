package com.project.beneficiary.services;

import com.project.beneficiary.BeneficiaryType;
import com.project.beneficiary.repositories.BeneficiaryRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class BeneficiaryTools {
    private final BeneficiaryRepository repository;

    public BeneficiaryTools(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @McpTool(
            name = "list_beneficiaries",
            description = "Liste les bénéficiaires avec leur identifiant, leur nom et leur type.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<BeneficiarySummary> listBeneficiaries() {
        return repository.findAll(Sort.by("nom", "prenom", "id")).stream()
                .map(beneficiary -> new BeneficiarySummary(
                        beneficiary.getId(), beneficiary.getNom(), beneficiary.getPrenom(), beneficiary.getType()))
                .toList();
    }

    public record BeneficiarySummary(UUID id, String nom, String prenom, BeneficiaryType type) {
    }
}
