package com.gpm.operations.service.mapper;

import com.gpm.operations.domain.DepenseDiverse;
import com.gpm.operations.service.dto.DepenseDiverseDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DepenseDiverse} and its DTO {@link DepenseDiverseDTO}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface DepenseDiverseMapper extends EntityMapper<DepenseDiverseDTO, DepenseDiverse> {}
