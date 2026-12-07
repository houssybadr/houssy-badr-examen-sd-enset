package com.project.transfer.events;

import com.project.transfer.TransferStatus;
import com.project.transfer.TransferType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferCreated(
        UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount, String description,
        Instant date, TransferType type, TransferStatus status) {
}
