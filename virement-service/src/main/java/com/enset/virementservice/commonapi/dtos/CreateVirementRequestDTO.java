package com.enset.virementservice.commonapi.dtos;

import com.enset.virementservice.commonapi.enums.TypeVirement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateVirementRequestDTO {
    @NotBlank(message = "L'identifiant du beneficiaire est obligatoire")
    private String beneficiaryId;

    @NotBlank(message = "Le RIB du compte debite est obligatoire")
    private String sourceAccountRib;

    @NotNull(message = "Le montant est obligatoire")
    private Double amount;

    private String description;

    @NotNull(message = "Le type de virement est obligatoire")
    private TypeVirement type;
}
