package com.project.transfer.dto;

import com.project.transfer.TransferStatus;
import jakarta.validation.constraints.NotNull;

public record TransferStatusRequest(@NotNull TransferStatus status) {
}
