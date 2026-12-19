package com.gpm.operations.service.mapper;

import com.gpm.operations.domain.DemandeEspece;
import com.gpm.operations.service.dto.DemandeEspeceDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DemandeEspece} and its DTO {@link DemandeEspeceDTO}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface DemandeEspeceMapper extends EntityMapper<DemandeEspeceDTO, DemandeEspece> {}
