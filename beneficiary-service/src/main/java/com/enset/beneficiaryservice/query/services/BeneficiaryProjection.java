package com.enset.beneficiaryservice.query.services;

import com.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import com.enset.beneficiaryservice.commonapi.exceptions.BeneficiaryNotFoundException;
import com.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByRibQuery;
import com.enset.beneficiaryservice.query.entities.Beneficiary;
import com.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ProcessingGroup("beneficiaries")
@RequiredArgsConstructor
@Slf4j
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        log.info("Projection BeneficiaryCreatedEvent for id={}", event.getId());
        Beneficiary beneficiary = Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .type(event.getType())
                .build();
        repository.save(beneficiary);
    }

    @QueryHandler
    public List<Beneficiary> handle(GetAllBeneficiariesQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.getId())
                .orElseThrow(() -> new BeneficiaryNotFoundException("Beneficiaire introuvable avec id=" + query.getId()));
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByRibQuery query) {
        return repository.findByRib(query.getRib())
                .orElseThrow(() -> new BeneficiaryNotFoundException("Beneficiaire introuvable avec rib=" + query.getRib()));
    }
}
