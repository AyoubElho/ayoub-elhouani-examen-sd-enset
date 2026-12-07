package com.enset.beneficiaryservice.query.entities;

import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Beneficiary {
    @Id
    private String id;
    private String nom;
    private String prenom;

    @Column(unique = true, nullable = false, length = 24)
    private String rib;

    @Enumerated(EnumType.STRING)
    private TypePersonne type;
}
