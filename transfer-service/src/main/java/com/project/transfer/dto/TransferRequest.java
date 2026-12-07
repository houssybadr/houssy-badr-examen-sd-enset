package com.project.transfer.dto;

import com.project.transfer.TransferType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequest(
        @NotNull UUID beneficiaryId,
        @NotBlank @Pattern(regexp = "[0-9]{24}") String sourceRib,
        @NotNull BigDecimal amount,
        @NotBlank String description,
        @NotNull TransferType type) {
}
