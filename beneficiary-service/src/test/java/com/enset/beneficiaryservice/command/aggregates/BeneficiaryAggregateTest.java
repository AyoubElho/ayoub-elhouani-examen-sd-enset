package com.enset.beneficiaryservice.command.aggregates;

import com.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import com.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import com.enset.beneficiaryservice.commonapi.exceptions.InvalidRibException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class BeneficiaryAggregateTest {

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void shouldCreateBeneficiaryWhenRibIsValid() {
        String id = UUID.randomUUID().toString();
        String validRib = "123456789012345678901234";

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(id, "Alami", "Sara", validRib, TypePersonne.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(id, "Alami", "Sara", validRib, TypePersonne.PHYSIQUE));
    }

    @Test
    void shouldRejectBeneficiaryWhenRibFormatIsInvalid() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(id, "Alami", "Sara", "12345", TypePersonne.PHYSIQUE))
                .expectException(InvalidRibException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectBeneficiaryWhenRibIsAllZeros() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(id, "TechCorp", "SARL", "000000000000000000000000", TypePersonne.MORALE))
                .expectException(InvalidRibException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectBeneficiaryWhenNomIsBlank() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(id, "  ", "Sara", "123456789012345678901234", TypePersonne.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }
}
