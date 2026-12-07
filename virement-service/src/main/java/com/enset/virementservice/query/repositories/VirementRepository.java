package com.enset.virementservice.query.repositories;

import com.enset.virementservice.query.entities.Virement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VirementRepository extends JpaRepository<Virement, String> {
    List<Virement> findByBeneficiaryId(String beneficiaryId);
}
