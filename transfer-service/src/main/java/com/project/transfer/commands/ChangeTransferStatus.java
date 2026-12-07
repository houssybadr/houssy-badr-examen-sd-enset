package com.project.transfer.commands;

import com.project.transfer.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record ChangeTransferStatus(@TargetAggregateIdentifier UUID id, TransferStatus status) {
}
