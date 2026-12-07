package com.enset.beneficiaryservice.commonapi.events;

import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BeneficiaryCreatedEvent {
    private final String id;
    private final String nom;
    private final String prenom;
    private final String rib;
    private final TypePersonne type;
}
