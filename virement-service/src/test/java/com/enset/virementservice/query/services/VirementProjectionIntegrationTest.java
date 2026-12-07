package com.enset.virementservice.query.services;

import com.enset.virementservice.commonapi.commands.CreateVirementCommand;
import com.enset.virementservice.commonapi.commands.UpdateVirementStatusCommand;
import com.enset.virementservice.commonapi.enums.StatutVirement;
import com.enset.virementservice.commonapi.enums.TypeVirement;
import com.enset.virementservice.commonapi.queries.GetVirementByIdQuery;
import com.enset.virementservice.query.entities.Virement;
import com.enset.virementservice.query.repositories.VirementRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class VirementProjectionIntegrationTest {

    @Autowired
    private CommandGateway commandGateway;

    @Autowired
    private QueryGateway queryGateway;

    @Autowired
    private VirementRepository repository;

    @BeforeEach
    void cleanDb() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateAndUpdateVirementStatusThroughCqrsPipeline() throws InterruptedException {
        String id = UUID.randomUUID().toString();

        commandGateway.sendAndWait(new CreateVirementCommand(
                id,
                "ben-1",
                "230810000012345678901234",
                2000.0,
                "Virement test",
                LocalDateTime.now(),
                TypeVirement.INSTANTANE
        ));
        Thread.sleep(500);

        Virement created = queryGateway.query(
                new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)
        ).join();
        assertThat(created.getStatus()).isEqualTo(StatutVirement.PENDING);

        commandGateway.sendAndWait(new UpdateVirementStatusCommand(id, StatutVirement.EXECUTED));
        Thread.sleep(500);

        Virement updated = queryGateway.query(
                new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)
        ).join();
        assertThat(updated.getStatus()).isEqualTo(StatutVirement.EXECUTED);
    }
}
