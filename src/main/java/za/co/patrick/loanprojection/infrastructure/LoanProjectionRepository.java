package za.co.patrick.loanprojection.infrastructure;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LoanProjectionRepository extends JpaRepository<LoanProjectionEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = {"extraPayments", "recurringExtraPayments", "interestRateAdjustments", "scheduleEntries"})
    Optional<LoanProjectionEntity> findById(UUID uuid);
}
