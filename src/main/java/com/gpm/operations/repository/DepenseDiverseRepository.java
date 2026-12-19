package com.gpm.operations.repository;

import com.gpm.operations.domain.DepenseDiverse;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data SQL repository for the DepenseDiverse entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DepenseDiverseRepository extends JpaRepository<DepenseDiverse, Long> {
    /** Dépenses d'un work order, hors statut donné (ex. ANNULE), de la plus récente à la plus ancienne. */
    List<DepenseDiverse> findByWorkOrderIdAndStatutNotOrderByDateDesc(Long workOrderId, String statut);
}
