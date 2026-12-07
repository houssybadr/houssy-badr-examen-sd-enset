package com.project.transfer.entities;

import com.project.transfer.TransferStatus;
import com.project.transfer.TransferType;
import com.project.transfer.events.TransferCreated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bank_transfer")
public class Transfer {
    @Id
    private UUID id;

    private UUID beneficiaryId;

    @Column(length = 24)
    private String sourceRib;

    @Column(columnDefinition = "DECFLOAT")
    private BigDecimal amount;

    @Lob
    private String description;

    private Instant date;

    @Enumerated(EnumType.STRING)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    protected Transfer() {
    }

    public Transfer(TransferCreated event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.amount = event.amount();
        this.description = event.description();
        this.date = event.date();
        this.type = event.type();
        this.status = event.status();
    }

    public UUID getId() {
        return id;
    }

    public UUID getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getSourceRib() {
        return sourceRib;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Instant getDate() {
        return date;
    }

    public TransferType getType() {
        return type;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }
}
