package com.enset.virementservice.commonapi.commands;

import com.enset.virementservice.commonapi.enums.TypeVirement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CreateVirementCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final String beneficiaryId;
    private final String sourceAccountRib;
    private final Double amount;
    private final String description;
    private final LocalDateTime date;
    private final TypeVirement type;
}
