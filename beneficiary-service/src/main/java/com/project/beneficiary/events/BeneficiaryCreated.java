package com.project.beneficiary.events;

import com.project.beneficiary.BeneficiaryType;

import java.util.UUID;

public record BeneficiaryCreated(UUID id, String nom, String prenom, String rib, BeneficiaryType type) {
}
