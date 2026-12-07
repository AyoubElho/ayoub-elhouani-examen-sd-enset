package com.enset.beneficiaryservice.query.services;

import com.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import com.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByRibQuery;
import com.enset.beneficiaryservice.query.entities.Beneficiary;
import com.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BeneficiaryProjectionIntegrationTest {

    @Autowired
    private CommandGateway commandGateway;

    @Autowired
    private QueryGateway queryGateway;

    @Autowired
    private BeneficiaryRepository repository;

    @BeforeEach
    void cleanDb() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateAndQueryBeneficiaryThroughCqrsPipeline() throws InterruptedException {
        String id = UUID.randomUUID().toString();
        String rib = "230810000012345678901234";

        commandGateway.sendAndWait(new CreateBeneficiaryCommand(id, "Bennani", "Youssef", rib, TypePersonne.PHYSIQUE));
        Thread.sleep(500);

        List<Beneficiary> all = queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiary.class)
        ).join();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getNom()).isEqualTo("Bennani");

        Beneficiary byId = queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
        assertThat(byId.getRib()).isEqualTo(rib);

        Beneficiary byRib = queryGateway.query(
                new GetBeneficiaryByRibQuery(rib),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
        assertThat(byRib.getId()).isEqualTo(id);
    }
}
