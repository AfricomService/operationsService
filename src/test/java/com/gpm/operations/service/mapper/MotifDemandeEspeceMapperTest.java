package com.gpm.operations.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MotifDemandeEspeceMapperTest {

    private MotifDemandeEspeceMapper motifDemandeEspeceMapper;

    @BeforeEach
    public void setUp() {
        motifDemandeEspeceMapper = new MotifDemandeEspeceMapperImpl();
    }
}
