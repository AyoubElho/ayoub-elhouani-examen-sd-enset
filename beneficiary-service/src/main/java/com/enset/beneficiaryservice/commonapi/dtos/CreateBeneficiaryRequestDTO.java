package com.enset.beneficiaryservice.commonapi.dtos;

import com.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBeneficiaryRequestDTO {
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prenom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le RIB est obligatoire")
    private String rib;

    @NotNull(message = "Le type de personne est obligatoire")
    private TypePersonne type;
}
