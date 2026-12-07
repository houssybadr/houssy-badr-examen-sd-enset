package com.project.beneficiary.entities;

import com.project.beneficiary.BeneficiaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.util.UUID;

@Entity
public class Beneficiary {
    @Id
    private UUID id;
    private String nom;
    private String prenom;

    @Column(length = 24)
    private String rib;

    @Enumerated(EnumType.STRING)
    private BeneficiaryType type;

    protected Beneficiary() {
    }

    public Beneficiary(UUID id, String nom, String prenom, String rib, BeneficiaryType type) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getRib() {
        return rib;
    }

    public BeneficiaryType getType() {
        return type;
    }
}
