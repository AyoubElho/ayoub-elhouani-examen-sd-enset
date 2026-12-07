package com.enset.beneficiaryservice.query.repositories;

import com.enset.beneficiaryservice.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
    Optional<Beneficiary> findByRib(String rib);
}
