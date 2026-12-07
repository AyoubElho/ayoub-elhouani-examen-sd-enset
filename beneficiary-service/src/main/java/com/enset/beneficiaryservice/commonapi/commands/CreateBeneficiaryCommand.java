package com.enset.beneficiaryservice.commonapi.commands;

import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class CreateBeneficiaryCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final String nom;
    private final String prenom;
    private final String rib;
    private final TypePersonne type;
}
