package com.enset.virementservice.commonapi.dtos;

import com.enset.virementservice.commonapi.enums.StatutVirement;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateVirementStatusRequestDTO {
    @NotNull(message = "Le nouveau statut est obligatoire")
    private StatutVirement status;
}
