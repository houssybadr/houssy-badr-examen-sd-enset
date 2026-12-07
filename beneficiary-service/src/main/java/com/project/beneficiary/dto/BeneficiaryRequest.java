package com.project.beneficiary.dto;

import com.project.beneficiary.BeneficiaryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank String rib,
        @NotNull BeneficiaryType type) {
}
