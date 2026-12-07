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
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

class VirementAggregateTest {

    private FixtureConfiguration<VirementAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(VirementAggregate.class);
    }

    @Test
    void shouldCreateVirementWhenAmountAndBalanceAreValid() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(id, "ben-1", "230810000012345678901234", 1500.0, "Loyer", now, TypeVirement.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementCreatedEvent(id, "ben-1", "230810000012345678901234", 1500.0, "Loyer", now, TypeVirement.NORMAL, StatutVirement.PENDING));
    }

    @Test
    void shouldRejectVirementWhenAmountIsNotStrictlyGreaterThan100() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(id, "ben-1", "230810000012345678901234", 100.0, "Test", LocalDateTime.now(), TypeVirement.INSTANTANE))
                .expectException(InvalidAmountException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectVirementWhenBalanceIsInsufficient() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(id, "ben-1", "230810000012345678901234", 90000.0, "Achat", LocalDateTime.now(), TypeVirement.NORMAL))
                .expectException(InsufficientBalanceException.class)
                .expectNoEvents();
    }

    @Test
    void shouldAllowTransitionFromPendingToExecuted() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        fixture.given(new VirementCreatedEvent(id, "ben-1", "230810000012345678901234", 500.0, "Facture", now, TypeVirement.NORMAL, StatutVirement.PENDING))
                .when(new UpdateVirementStatusCommand(id, StatutVirement.EXECUTED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementStatusUpdatedEvent(id, StatutVirement.EXECUTED));
    }

    @Test
    void shouldRejectTransitionFromExecutedToCanceled() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        fixture.given(
                        new VirementCreatedEvent(id, "ben-1", "230810000012345678901234", 500.0, "Facture", now, TypeVirement.NORMAL, StatutVirement.PENDING),
                        new VirementStatusUpdatedEvent(id, StatutVirement.EXECUTED)
                )
                .when(new UpdateVirementStatusCommand(id, StatutVirement.CANCELED))
                .expectException(InvalidStateTransitionException.class)
                .expectNoEvents();
    }
}
