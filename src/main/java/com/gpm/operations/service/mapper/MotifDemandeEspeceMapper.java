package com.gpm.operations.service.mapper;

import com.gpm.operations.domain.MotifDemandeEspece;
import com.gpm.operations.service.dto.MotifDemandeEspeceDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link MotifDemandeEspece} and its DTO {@link MotifDemandeEspeceDTO}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface MotifDemandeEspeceMapper extends EntityMapper<MotifDemandeEspeceDTO, MotifDemandeEspece> {}
