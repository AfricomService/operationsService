package com.gpm.operations.repository;

import com.gpm.operations.domain.DemandeEspece;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data SQL repository for the DemandeEspece entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DemandeEspeceRepository extends JpaRepository<DemandeEspece, Long> {
    List<DemandeEspece> findByWorkOrderIdOrderByDateDesc(Long workOrderId);
}
