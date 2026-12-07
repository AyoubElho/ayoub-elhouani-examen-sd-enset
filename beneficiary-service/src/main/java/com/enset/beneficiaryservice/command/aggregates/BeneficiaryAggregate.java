package com.enset.beneficiaryservice.command.aggregates;

import com.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import com.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import com.enset.beneficiaryservice.commonapi.exceptions.InvalidRibException;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String beneficiaryId;
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne type;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        if (command.getNom() == null || command.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du beneficiaire est obligatoire");
        }
        if (command.getPrenom() == null || command.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prenom du beneficiaire est obligatoire");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de personne est obligatoire");
        }
        if (!isValidRib(command.getRib())) {
            throw new InvalidRibException("RIB invalide : " + command.getRib());
        }

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom().trim(),
                command.getPrenom().trim(),
                command.getRib().trim(),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.beneficiaryId = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    /**
     * Simule l'appel au service REST externe charge de la validation du RIB.
     * Un RIB marocain valide contient exactement 24 chiffres et n'est pas compose uniquement de zeros.
     */
    private boolean isValidRib(String rib) {
        if (rib == null) {
            return false;
        }
        String normalized = rib.trim();
        return normalized.matches("^\\d{24}$") && !normalized.equals("000000000000000000000000");
    }
}
