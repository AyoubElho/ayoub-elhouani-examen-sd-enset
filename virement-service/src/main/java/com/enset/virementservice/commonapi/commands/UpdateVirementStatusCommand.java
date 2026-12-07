package com.enset.virementservice.commonapi.commands;

import com.enset.virementservice.commonapi.enums.StatutVirement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class UpdateVirementStatusCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final StatutVirement newStatus;
}
