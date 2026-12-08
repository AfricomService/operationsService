package com.gpm.operations.repository;

import com.gpm.operations.domain.AclSid;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data SQL repository for the AclSid entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AclSidRepository extends JpaRepository<AclSid, Long> {
    Optional<AclSid> findBySidTypeAndSidValue(String sidType, String sidValue);

    List<AclSid> findBySidTypeAndSidValueIn(String sidType, Collection<String> sidValues);

    List<AclSid> findByIdIn(List<Long> ids);
}
