package com.project.transfer.config;

import com.project.transfer.TransferType;
import com.project.transfer.commands.CreateTransfer;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class DemoTransfers implements ApplicationRunner {
    private final EventStore eventStore;
    private final CommandGateway commandGateway;

    public DemoTransfers(EventStore eventStore, CommandGateway commandGateway) {
        this.eventStore = eventStore;
        this.commandGateway = commandGateway;
    }

    @Override
    public void run(ApplicationArguments args) {
        createIfAbsent(new CreateTransfer(
                UUID.fromString("20000000-0000-0000-0000-000000000001"),
                UUID.fromString("10000000-0000-0000-0000-000000000001"),
                "234567000000000000000168", BigDecimal.valueOf(350), "Remboursement",
                Instant.parse("2026-12-07T08:00:00Z"), TransferType.NORMAL));
        createIfAbsent(new CreateTransfer(
                UUID.fromString("20000000-0000-0000-0000-000000000002"),
                UUID.fromString("10000000-0000-0000-0000-000000000002"),
                "234567000000000000000265", BigDecimal.valueOf(750), "Prestation",
                Instant.parse("2026-12-07T08:05:00Z"), TransferType.INSTANTANE));
    }

    private void createIfAbsent(CreateTransfer command) {
        if (!eventStore.readEvents(command.id().toString()).hasNext()) {
            commandGateway.sendAndWait(command);
        }
    }
}
