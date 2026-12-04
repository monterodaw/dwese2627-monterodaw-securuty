package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.repositories.ProvinceRepository;
import org.iesalixar.daw2.dwese2627_ud04_examen.repositories.RegionRepository;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.*;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Province;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Region;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.ProvinceMapper;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.RegionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProvinceServiceImpl implements ProvinceService {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceServiceImpl.class);

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Override
    public Page<ProvinceDTO> list(Pageable pageable) {
        logger.info("Listing provinces with pagination: {}", pageable);

        Page<ProvinceDTO> provinces = provinceRepository.findAll(pageable)
                .map(ProvinceMapper::toDTO);

        logger.info("Retrieved {} provinces from a total of {}.",
                provinces.getNumberOfElements(), provinces.getTotalElements());

        return provinces;
    }

    @Override
    public List<RegionDTO> listRegionsForSelect() {
        logger.info("Listing all regions for province selection.");

        List<Region> listRegions = regionRepository.findAll();

        List<RegionDTO> regions = RegionMapper.toDTOList(listRegions);

        logger.info("Retrieved {} regions for province selection.", regions.size());

        return regions;
    }

    @Override
    public ProvinceUpdateDTO getForEdit(Long id) {
        logger.info("Retrieving province with id: {} for editing.", id);

        Province province = provinceRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Province with id: {} not found.", id);
                    return new ResourceNotFoundException("province", "id", id);
                });

        ProvinceUpdateDTO dto = ProvinceMapper.toUpdateDTO(province);

        logger.info("Retrieved province with id: {} for editing.", id);

        return dto;
    }

    @Override
    public void create(ProvinceCreateDTO dto) {
        logger.info("Creating a new province with code: {} and name: {}.",
                dto.getCode(), dto.getName());

        if (provinceRepository.existsByCode(dto.getCode())) {
            logger.warn("Cannot create province. Code: {} already exists.", dto.getCode());
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }

        Province province = ProvinceMapper.toEntity(dto);

        provinceRepository.save(province);

        logger.info("Province creation completed for id: {}", province.getId());
    }

    @Override
    public void update(ProvinceUpdateDTO dto) {
        logger.info("Updating province with id: {}", dto.getId());

        if (provinceRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            logger.warn("Cannot update province with id: {}. Code: {} already exists.",
                    dto.getId(), dto.getCode());
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }

        Province province = provinceRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("Province with id: {} not found.", dto.getId());
                    return new ResourceNotFoundException("province", "id", dto.getId());
                });

        ProvinceMapper.copyToExistingEntity(dto, province);

        provinceRepository.save(province);

        logger.info("Province update completed for id: {}", province.getId());
    }

    @Override
    public void delete(Long id) {
        logger.info("Deleting province with id: {}", id);

        if (!provinceRepository.existsById(id)) {
            logger.warn("Cannot delete province. Province with id: {} not found.", id);
            throw new ResourceNotFoundException("province", "id", id);
        }

        provinceRepository.deleteById(id);

        logger.info("Province deletion completed for id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceDetailDTO getDetail(Long id) {
        logger.info("Retrieving details for province with id: {}", id);

        Province province = provinceRepository.findByIdWithRegion(id)
                .orElseThrow(() -> {
                    logger.warn("Province with id: {} not found.", id);
                    return new ResourceNotFoundException("province", "id", id);
                });

        ProvinceDetailDTO dto = ProvinceMapper.toDetailDTO(province);

        logger.info("Retrieved details for province with id: {}", id);

        return dto;
    }
}