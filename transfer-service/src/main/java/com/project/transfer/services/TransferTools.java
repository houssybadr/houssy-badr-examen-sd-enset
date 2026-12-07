package com.project.transfer.services;

import com.project.transfer.TransferStatus;
import com.project.transfer.TransferType;
import com.project.transfer.repositories.TransferRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class TransferTools {
    private final TransferRepository repository;

    public TransferTools(TransferRepository repository) {
        this.repository = repository;
    }

    @McpTool(
            name = "list_transfers",
            description = "Liste les virements avec le bénéficiaire, le montant en dirhams, la date, le type et l'état.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<TransferSummary> listTransfers() {
        return repository.findAll(Sort.by("date", "id")).stream()
                .map(transfer -> new TransferSummary(
                        transfer.getId(), transfer.getBeneficiaryId(), transfer.getAmount(),
                        transfer.getDate(), transfer.getType(), transfer.getStatus()))
                .toList();
    }

    public record TransferSummary(
            UUID id, UUID beneficiaryId, BigDecimal amount, Instant date, TransferType type, TransferStatus status) {
    }
}
