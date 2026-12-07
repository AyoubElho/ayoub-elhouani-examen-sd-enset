package com.enset.virementservice.query.entities;

import com.enset.virementservice.commonapi.enums.StatutVirement;
import com.enset.virementservice.commonapi.enums.TypeVirement;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Virement {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceAccountRib;
    private Double amount;
    private String description;
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private TypeVirement type;

    @Enumerated(EnumType.STRING)
    private StatutVirement status;
}
