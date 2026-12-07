package com.enset.virementservice.commonapi.events;

import com.enset.virementservice.commonapi.enums.StatutVirement;
import com.enset.virementservice.commonapi.enums.TypeVirement;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class VirementCreatedEvent {
    private final String id;
    private final String beneficiaryId;
    private final String sourceAccountRib;
    private final Double amount;
    private final String description;
    private final LocalDateTime date;
    private final TypeVirement type;
    private final StatutVirement status;
}
