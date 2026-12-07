package com.enset.beneficiaryservice.query.mcp;

import com.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import com.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByRibQuery;
import com.enset.beneficiaryservice.query.entities.Beneficiary;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    @Tool(description = "Recuperer la liste de tous les beneficiaires enregistres")
    public List<Beneficiary> getAllBeneficiaries() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiary.class)
        ).join();
    }

    @Tool(description = "Recuperer un beneficiaire par son identifiant unique")
    public Beneficiary getBeneficiaryById(@ToolParam(description = "Identifiant du beneficiaire") String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }

    @Tool(description = "Rechercher un beneficiaire par son numero RIB a 24 chiffres")
    public Beneficiary getBeneficiaryByRib(@ToolParam(description = "Numero RIB du beneficiaire") String rib) {
        return queryGateway.query(
                new GetBeneficiaryByRibQuery(rib),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }
}
