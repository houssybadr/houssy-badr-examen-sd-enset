package com.project.beneficiary.config;

import com.project.beneficiary.BeneficiaryType;
import com.project.beneficiary.commands.CreateBeneficiary;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DemoBeneficiaries implements ApplicationRunner {
    private final EventStore eventStore;
    private final CommandGateway commandGateway;

    public DemoBeneficiaries(EventStore eventStore, CommandGateway commandGateway) {
        this.eventStore = eventStore;
        this.commandGateway = commandGateway;
    }

    @Override
    public void run(ApplicationArguments args) {
        createIfAbsent(new CreateBeneficiary(
                UUID.fromString("10000000-0000-0000-0000-000000000001"),
                "Amrani", "Salma", "123456000000000000000188", BeneficiaryType.PHYSIQUE));
        createIfAbsent(new CreateBeneficiary(
                UUID.fromString("10000000-0000-0000-0000-000000000002"),
                "Atlas", "Services", "123456000000000000000285", BeneficiaryType.MORALE));
    }

    private void createIfAbsent(CreateBeneficiary command) {
        if (!eventStore.readEvents(command.id().toString()).hasNext()) {
            commandGateway.sendAndWait(command);
        }
    }
}
