package com.gpm.operations.service.mapper;

import com.gpm.operations.domain.WorkOrderPhaseOt;
import com.gpm.operations.service.dto.WorkOrderPhaseOtDTO;
import org.mapstruct.Mapper;

/**
 * Mapper for the entity {@link WorkOrderPhaseOt} and its DTO {@link WorkOrderPhaseOtDTO}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface WorkOrderPhaseOtMapper extends EntityMapper<WorkOrderPhaseOtDTO, WorkOrderPhaseOt> {}
