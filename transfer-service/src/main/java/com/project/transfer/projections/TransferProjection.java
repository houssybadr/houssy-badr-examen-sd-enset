package com.project.transfer.projections;

import com.project.transfer.entities.Transfer;
import com.project.transfer.events.TransferCreated;
import com.project.transfer.events.TransferStatusChanged;
import com.project.transfer.repositories.TransferRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("transfers")
public class TransferProjection {
    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreated event) {
        repository.save(new Transfer(event));
    }

    @EventHandler
    public void on(TransferStatusChanged event) {
        Transfer transfer = repository.findById(event.id()).orElseThrow();
        transfer.setStatus(event.status());
        repository.save(transfer);
    }
}
