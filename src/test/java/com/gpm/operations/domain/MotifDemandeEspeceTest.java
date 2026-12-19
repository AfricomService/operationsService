package com.gpm.operations.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.gpm.operations.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MotifDemandeEspeceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MotifDemandeEspece.class);
        MotifDemandeEspece motifDemandeEspece1 = new MotifDemandeEspece();
        motifDemandeEspece1.setId(1L);
        MotifDemandeEspece motifDemandeEspece2 = new MotifDemandeEspece();
        motifDemandeEspece2.setId(motifDemandeEspece1.getId());
        assertThat(motifDemandeEspece1).isEqualTo(motifDemandeEspece2);
        motifDemandeEspece2.setId(2L);
        assertThat(motifDemandeEspece1).isNotEqualTo(motifDemandeEspece2);
        motifDemandeEspece1.setId(null);
        assertThat(motifDemandeEspece1).isNotEqualTo(motifDemandeEspece2);
    }
}
