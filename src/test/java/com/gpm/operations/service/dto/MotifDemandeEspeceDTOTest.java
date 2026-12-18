package com.gpm.operations.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.gpm.operations.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MotifDemandeEspeceDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(MotifDemandeEspeceDTO.class);
        MotifDemandeEspeceDTO motifDemandeEspeceDTO1 = new MotifDemandeEspeceDTO();
        motifDemandeEspeceDTO1.setId(1L);
        MotifDemandeEspeceDTO motifDemandeEspeceDTO2 = new MotifDemandeEspeceDTO();
        assertThat(motifDemandeEspeceDTO1).isNotEqualTo(motifDemandeEspeceDTO2);
        motifDemandeEspeceDTO2.setId(motifDemandeEspeceDTO1.getId());
        assertThat(motifDemandeEspeceDTO1).isEqualTo(motifDemandeEspeceDTO2);
        motifDemandeEspeceDTO2.setId(2L);
        assertThat(motifDemandeEspeceDTO1).isNotEqualTo(motifDemandeEspeceDTO2);
        motifDemandeEspeceDTO1.setId(null);
        assertThat(motifDemandeEspeceDTO1).isNotEqualTo(motifDemandeEspeceDTO2);
    }
}
