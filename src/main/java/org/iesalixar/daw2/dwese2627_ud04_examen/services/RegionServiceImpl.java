package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Region;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.dwese2627_ud04_examen.repositories.RegionRepository;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.RegionCreateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.RegionDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.RegionDetailDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.RegionUpdateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.RegionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RegionServiceImpl implements RegionService {

    private static final Logger logger = LoggerFactory.getLogger(RegionServiceImpl.class);

    @Autowired
    private RegionRepository regionRepository;

    @Override
    public Page<RegionDTO> list(Pageable pageable) {
        logger.info("Listing regions with pagination: {}", pageable);

        Page<RegionDTO> regions = regionRepository.findAll(pageable)
                .map(RegionMapper::toDTO);

        logger.info("Retrieved {} regions from a total of {}.",
                regions.getNumberOfElements(), regions.getTotalElements());

        return regions;
    }

    @Override
    public RegionUpdateDTO getForEdit(Long id) {
        logger.info("Retrieving region with id: {} for editing.", id);

        Region region = regionRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Region with id: {} not found.", id);
                    return new ResourceNotFoundException("region", "id", id);
                });

        RegionUpdateDTO dto = RegionMapper.toUpdateDTO(region);

        logger.info("Retrieved region with id: {} for editing.", id);

        return dto;
    }

    @Override
    public void create(RegionCreateDTO dto) {
        logger.info("Creating a new region with code: {} and name: {}.",
                dto.getCode(), dto.getName());

        if (regionRepository.existsByCode(dto.getCode())) {
            logger.warn("Cannot create region. Code: {} already exists.", dto.getCode());
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = RegionMapper.toEntity(dto);

        regionRepository.save(region);

        logger.info("Region creation completed for id: {}", region.getId());
    }

    @Override
    public void update(RegionUpdateDTO dto) {
        logger.info("Updating region with id: {}", dto.getId());

        if (regionRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            logger.warn("Cannot update region with id: {}. Code: {} already exists.",
                    dto.getId(), dto.getCode());
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = regionRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("Region with id: {} not found.", dto.getId());
                    return new ResourceNotFoundException("region", "id", dto.getId());
                });

        RegionMapper.copyToExistingEntity(dto, region);

        regionRepository.save(region);

        logger.info("Region update completed for id: {}", region.getId());
    }

    @Override
    public void delete(Long id) {
        logger.info("Deleting region with id: {}", id);

        if (!regionRepository.existsById(id)) {
            logger.warn("Cannot delete region. Region with id: {} not found.", id);
            throw new ResourceNotFoundException("region", "id", id);
        }

        regionRepository.deleteById(id);

        logger.info("Region deletion completed for id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public RegionDetailDTO getDetail(Long id) {
        logger.info("Retrieving details for region with id: {}", id);

        Region region = regionRepository.findByIdWithProvinces(id)
                .orElseThrow(() -> {
                    logger.warn("Region with id: {} not found.", id);
                    return new ResourceNotFoundException("region", "id", id);
                });

        RegionDetailDTO dto = RegionMapper.toDetailDTO(region);

        logger.info("Retrieved details for region with id: {}", id);

        return dto;
    }
}