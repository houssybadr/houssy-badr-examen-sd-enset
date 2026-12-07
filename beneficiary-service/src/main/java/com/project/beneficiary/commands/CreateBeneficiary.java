package com.project.beneficiary.commands;

import com.project.beneficiary.BeneficiaryType;

import java.util.UUID;

public record CreateBeneficiary(UUID id, String nom, String prenom, String rib, BeneficiaryType type) {
}
