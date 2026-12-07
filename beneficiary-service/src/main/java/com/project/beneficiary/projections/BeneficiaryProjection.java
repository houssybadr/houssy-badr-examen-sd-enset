package com.project.beneficiary.projections;

import com.project.beneficiary.entities.Beneficiary;
import com.project.beneficiary.events.BeneficiaryCreated;
import com.project.beneficiary.repositories.BeneficiaryRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("beneficiaries")
public class BeneficiaryProjection {
    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreated event) {
        repository.save(new Beneficiary(event.id(), event.nom(), event.prenom(), event.rib(), event.type()));
    }
}
