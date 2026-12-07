package com.enset.virementservice.commonapi.events;

import com.enset.virementservice.commonapi.enums.StatutVirement;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VirementStatusUpdatedEvent {
    private final String id;
    private final StatutVirement status;
}
