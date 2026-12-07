package com.enset.virementservice.command.aggregates;

import com.enset.virementservice.commonapi.commands.CreateVirementCommand;
import com.enset.virementservice.commonapi.commands.UpdateVirementStatusCommand;
import com.enset.virementservice.commonapi.enums.StatutVirement;
import com.enset.virementservice.commonapi.enums.TypeVirement;
import com.enset.virementservice.commonapi.events.VirementCreatedEvent;
import com.enset.virementservice.commonapi.events.VirementStatusUpdatedEvent;
import com.enset.virementservice.commonapi.exceptions.InsufficientBalanceException;
import com.enset.virementservice.commonapi.exceptions.InvalidAmountException;
import com.enset.virementservice.commonapi.exceptions.InvalidStateTransitionException;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Aggregate
@NoArgsConstructor
public class VirementAggregate {

    private static final double MIN_AMOUNT = 100.0;
    private static final double DEFAULT_SIMULATED_BALANCE = 50000.0;

    private static final Map<StatutVirement, Set<StatutVirement>> ALLOWED_TRANSITIONS = Map.of(
            StatutVirement.PENDING, EnumSet.of(StatutVirement.EXECUTED, StatutVirement.REJECTED, StatutVirement.CANCELED),
            StatutVirement.EXECUTED, EnumSet.noneOf(StatutVirement.class),
            StatutVirement.REJECTED, EnumSet.noneOf(StatutVirement.class),
            StatutVirement.CANCELED, EnumSet.noneOf(StatutVirement.class)
    );

    @AggregateIdentifier
    private String virementId;
    private String beneficiaryId;
    private String sourceAccountRib;
    private Double amount;
    private String description;
    private LocalDateTime date;
    private TypeVirement type;
    private StatutVirement status;

    @CommandHandler
    public VirementAggregate(CreateVirementCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new IllegalArgumentException("L'identifiant du beneficiaire est obligatoire");
        }
        if (command.getSourceAccountRib() == null || command.getSourceAccountRib().isBlank()) {
            throw new IllegalArgumentException("Le RIB du compte debite est obligatoire");
        }
        if (command.getAmount() == null || command.getAmount() <= MIN_AMOUNT) {
            throw new InvalidAmountException("Le montant doit etre strictement superieur a 100 DH");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de virement est obligatoire");
        }
        if (!hasSufficientBalance(command.getSourceAccountRib(), command.getAmount())) {
            throw new InsufficientBalanceException("Solde insuffisant pour le compte : " + command.getSourceAccountRib());
        }

        AggregateLifecycle.apply(new VirementCreatedEvent(
                command.getId(),
                command.getBeneficiaryId(),
                command.getSourceAccountRib().trim(),
                command.getAmount(),
                command.getDescription(),
                command.getDate() != null ? command.getDate() : LocalDateTime.now(),
                command.getType(),
                StatutVirement.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateVirementStatusCommand command) {
        if (command.getNewStatus() == null) {
            throw new IllegalArgumentException("Le nouveau statut est obligatoire");
        }
        if (!isTransitionAllowed(this.status, command.getNewStatus())) {
            throw new InvalidStateTransitionException(
                    "Transition interdite de " + this.status + " vers " + command.getNewStatus()
            );
        }

        AggregateLifecycle.apply(new VirementStatusUpdatedEvent(
                this.virementId,
                command.getNewStatus()
        ));
    }

    @EventSourcingHandler
    public void on(VirementCreatedEvent event) {
        this.virementId = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceAccountRib = event.getSourceAccountRib();
        this.amount = event.getAmount();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(VirementStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }

    private boolean hasSufficientBalance(String sourceAccountRib, Double amount) {
        if (sourceAccountRib == null || sourceAccountRib.startsWith("000")) {
            return false;
        }
        return amount <= DEFAULT_SIMULATED_BALANCE;
    }

    private boolean isTransitionAllowed(StatutVirement current, StatutVirement target) {
        return ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(StatutVirement.class)).contains(target);
    }
}
