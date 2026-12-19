package com.gpm.operations.repository;

import com.gpm.operations.domain.MotifDemandeEspece;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data SQL repository for the MotifDemandeEspece entity.
 */
@SuppressWarnings("unused")
@Repository
public interface MotifDemandeEspeceRepository extends JpaRepository<MotifDemandeEspece, Long> {}
