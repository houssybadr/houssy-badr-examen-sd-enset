package com.project.transfer.aggregates;

import com.project.transfer.TransferStatus;
import com.project.transfer.commands.ChangeTransferStatus;
import com.project.transfer.commands.CreateTransfer;
import com.project.transfer.events.TransferCreated;
import com.project.transfer.events.TransferStatusChanged;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {
    private static final BigDecimal MINIMUM_AMOUNT = BigDecimal.valueOf(100);

    @AggregateIdentifier
    private UUID id;
    private TransferStatus status;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransfer command) {
        if (command.amount() == null || command.amount().compareTo(MINIMUM_AMOUNT) <= 0) {
            String reason = "Le montant doit être strictement supérieur à 100 DH.";
            throw new CommandExecutionException(reason, null, reason);
        }
        if (!hasSufficientBalance(command.sourceRib(), command.amount())) {
            String reason = "Le solde du compte débité est insuffisant.";
            throw new CommandExecutionException(reason, null, reason);
        }

        apply(new TransferCreated(
                command.id(), command.beneficiaryId(), command.sourceRib(), command.amount(),
                command.description(), command.date(), command.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ChangeTransferStatus command) {
        if (status != TransferStatus.PENDING || command.status() == null || command.status() == TransferStatus.PENDING) {
            String reason = "Seul un virement PENDING peut passer à un état final.";
            throw new CommandExecutionException(reason, null, reason);
        }
        apply(new TransferStatusChanged(id, command.status()));
    }

    @EventSourcingHandler
    public void on(TransferCreated event) {
        id = event.id();
        status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusChanged event) {
        status = event.status();
    }

    private boolean hasSufficientBalance(String sourceRib, BigDecimal amount) {
        if (sourceRib == null) {
            return false;
        }
        BigDecimal simulatedBalance = switch (sourceRib) {
            case "234567000000000000000168" -> BigDecimal.valueOf(5_000);
            case "234567000000000000000265" -> BigDecimal.valueOf(2_000);
            default -> BigDecimal.ZERO;
        };
        return simulatedBalance.compareTo(amount) >= 0;
    }
}
