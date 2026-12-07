package com.project.transfer.commands;

import com.project.transfer.TransferType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateTransfer(
        UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount, String description,
        Instant date, TransferType type) {
}
