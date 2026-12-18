package com.gpm.operations.service;

import com.gpm.operations.domain.MotifDemandeEspece;
import com.gpm.operations.repository.MotifDemandeEspeceRepository;
import com.gpm.operations.service.dto.MotifDemandeEspeceDTO;
import com.gpm.operations.service.mapper.MotifDemandeEspeceMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link MotifDemandeEspece}.
 */
@Service
@Transactional
public class MotifDemandeEspeceService {

    private final Logger log = LoggerFactory.getLogger(MotifDemandeEspeceService.class);

    private final MotifDemandeEspeceRepository motifDemandeEspeceRepository;

    private final MotifDemandeEspeceMapper motifDemandeEspeceMapper;

    public MotifDemandeEspeceService(
        MotifDemandeEspeceRepository motifDemandeEspeceRepository,
        MotifDemandeEspeceMapper motifDemandeEspeceMapper
    ) {
        this.motifDemandeEspeceRepository = motifDemandeEspeceRepository;
        this.motifDemandeEspeceMapper = motifDemandeEspeceMapper;
    }

    /**
     * Save a motifDemandeEspece.
     *
     * @param motifDemandeEspeceDTO the entity to save.
     * @return the persisted entity.
     */
    public MotifDemandeEspeceDTO save(MotifDemandeEspeceDTO motifDemandeEspeceDTO) {
        log.debug("Request to save MotifDemandeEspece : {}", motifDemandeEspeceDTO);
        MotifDemandeEspece motifDemandeEspece = motifDemandeEspeceMapper.toEntity(motifDemandeEspeceDTO);
        motifDemandeEspece = motifDemandeEspeceRepository.save(motifDemandeEspece);
        return motifDemandeEspeceMapper.toDto(motifDemandeEspece);
    }

    /**
     * Partially update a motifDemandeEspece.
     *
     * @param motifDemandeEspeceDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<MotifDemandeEspeceDTO> partialUpdate(MotifDemandeEspeceDTO motifDemandeEspeceDTO) {
        log.debug("Request to partially update MotifDemandeEspece : {}", motifDemandeEspeceDTO);

        return motifDemandeEspeceRepository
            .findById(motifDemandeEspeceDTO.getId())
            .map(existingMotifDemandeEspece -> {
                motifDemandeEspeceMapper.partialUpdate(existingMotifDemandeEspece, motifDemandeEspeceDTO);

                return existingMotifDemandeEspece;
            })
            .map(motifDemandeEspeceRepository::save)
            .map(motifDemandeEspeceMapper::toDto);
    }

    /**
     * Get all the motifDemandeEspeces.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<MotifDemandeEspeceDTO> findAll() {
        log.debug("Request to get all MotifDemandeEspeces");
        return motifDemandeEspeceRepository
            .findAll()
            .stream()
            .map(motifDemandeEspeceMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one motifDemandeEspece by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<MotifDemandeEspeceDTO> findOne(Long id) {
        log.debug("Request to get MotifDemandeEspece : {}", id);
        return motifDemandeEspeceRepository.findById(id).map(motifDemandeEspeceMapper::toDto);
    }

    /**
     * Delete the motifDemandeEspece by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete MotifDemandeEspece : {}", id);
        motifDemandeEspeceRepository.deleteById(id);
    }
}
