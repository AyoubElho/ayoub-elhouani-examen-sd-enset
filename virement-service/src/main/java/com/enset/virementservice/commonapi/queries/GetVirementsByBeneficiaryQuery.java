package com.enset.virementservice.commonapi.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetVirementsByBeneficiaryQuery {
    private final String beneficiaryId;
}
