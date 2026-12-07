package com.project.transfer.events;

import com.project.transfer.TransferStatus;

import java.util.UUID;

public record TransferStatusChanged(UUID id, TransferStatus status) {
}
