package com.enset.virementservice.commonapi.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetVirementByIdQuery {
    private final String id;
}
