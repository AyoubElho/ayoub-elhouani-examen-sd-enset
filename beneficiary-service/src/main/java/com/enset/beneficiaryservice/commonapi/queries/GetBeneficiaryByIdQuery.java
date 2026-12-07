package com.enset.beneficiaryservice.commonapi.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetBeneficiaryByIdQuery {
    private final String id;
}
