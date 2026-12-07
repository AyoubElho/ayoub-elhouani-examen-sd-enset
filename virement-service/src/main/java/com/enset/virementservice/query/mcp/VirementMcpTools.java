package com.enset.virementservice.query.mcp;

import com.enset.virementservice.commonapi.queries.GetAllVirementsQuery;
import com.enset.virementservice.commonapi.queries.GetVirementByIdQuery;
import com.enset.virementservice.commonapi.queries.GetVirementsByBeneficiaryQuery;
import com.enset.virementservice.query.entities.Virement;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VirementMcpTools {

    private final QueryGateway queryGateway;

    @Tool(description = "Recuperer la liste de tous les virements bancaires")
    public List<Virement> getAllVirements() {
        return queryGateway.query(
                new GetAllVirementsQuery(),
                ResponseTypes.multipleInstancesOf(Virement.class)
        ).join();
    }

    @Tool(description = "Recuperer les details d'un virement par son identifiant")
    public Virement getVirementById(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(
                new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)
        ).join();
    }

    @Tool(description = "Recuperer tous les virements associes a un beneficiaire donne")
    public List<Virement> getVirementsByBeneficiary(@ToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(
                new GetVirementsByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Virement.class)
        ).join();
    }
}
