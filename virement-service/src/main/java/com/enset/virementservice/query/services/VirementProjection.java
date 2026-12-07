package com.enset.virementservice.query.services;

import com.enset.virementservice.commonapi.events.VirementCreatedEvent;
import com.enset.virementservice.commonapi.events.VirementStatusUpdatedEvent;
import com.enset.virementservice.commonapi.exceptions.VirementNotFoundException;
import com.enset.virementservice.commonapi.queries.GetAllVirementsQuery;
import com.enset.virementservice.commonapi.queries.GetVirementByIdQuery;
import com.enset.virementservice.commonapi.queries.GetVirementsByBeneficiaryQuery;
import com.enset.virementservice.query.entities.Virement;
import com.enset.virementservice.query.repositories.VirementRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ProcessingGroup("virements")
@RequiredArgsConstructor
public class VirementProjection {

    private final VirementRepository repository;

    @EventHandler
    public void on(VirementCreatedEvent event) {
        Virement virement = Virement.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceAccountRib(event.getSourceAccountRib())
                .amount(event.getAmount())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .status(event.getStatus())
                .build();
        repository.save(virement);
    }

    @EventHandler
    public void on(VirementStatusUpdatedEvent event) {
        Virement virement = repository.findById(event.getId())
                .orElseThrow(() -> new VirementNotFoundException("Virement introuvable avec id=" + event.getId()));
        virement.setStatus(event.getStatus());
        repository.save(virement);
    }

    @QueryHandler
    public List<Virement> handle(GetAllVirementsQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Virement handle(GetVirementByIdQuery query) {
        return repository.findById(query.getId())
                .orElseThrow(() -> new VirementNotFoundException("Virement introuvable avec id=" + query.getId()));
    }

    @QueryHandler
    public List<Virement> handle(GetVirementsByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.getBeneficiaryId());
    }
}
