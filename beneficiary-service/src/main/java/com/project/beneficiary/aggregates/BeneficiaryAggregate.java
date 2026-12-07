package com.project.beneficiary.aggregates;

import com.project.beneficiary.commands.CreateBeneficiary;
import com.project.beneficiary.events.BeneficiaryCreated;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;
import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {
    private static final BigInteger RIB_MODULUS = BigInteger.valueOf(97);

    @AggregateIdentifier
    private UUID id;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiary command) {
        if (command.id() == null || command.nom() == null || command.nom().isBlank()
                || command.prenom() == null || command.prenom().isBlank() || command.type() == null) {
            throw new CommandExecutionException("Bénéficiaire incomplet.", null, "INVALID_BENEFICIARY");
        }
        if (!isValidRib(command.rib())) {
            throw new CommandExecutionException(
                    "Le RIB doit contenir 24 chiffres et une clé valide.", null, "INVALID_RIB");
        }

        apply(new BeneficiaryCreated(command.id(), command.nom(), command.prenom(), command.rib(), command.type()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreated event) {
        id = event.id();
    }

    private boolean isValidRib(String rib) {
        return rib != null && rib.matches("[0-9]{22}(0[1-9]|[1-8][0-9]|9[0-7])")
                && new BigInteger(rib).mod(RIB_MODULUS).signum() == 0;
    }
}
