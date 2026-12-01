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

/**
 * Implementación del servicio de Regions.
 * <p>
 * Centraliza la lógica de negocio y los casos de uso relacionados con {@code Region}:
 * <ul>
 *   <li>Listado paginado.</li>
 *   <li>Alta / edición / borrado.</li>
 *   <li>Detalle de la región con sus provincias asociadas.</li>
 *   <li>Regla de negocio: el {@code code} de Region debe ser único.</li>
 * </ul>
 *
 * Además, encapsula el acceso a datos mediante {@link RegionRepository},
 * y transforma Entities ↔ DTOs usando {@link RegionMapper}.
 * </p>
 *
 * <p>
 * Este diseño facilita que el Controller MVC se limite a:
 * <ul>
 *   <li>Validar formularios.</li>
 *   <li>Gestionar Model/RedirectAttributes.</li>
 *   <li>Traducir excepciones semánticas a mensajes (o a HTTP en REST).</li>
 * </ul>
 * </p>
 */
@Service
@Transactional
public class RegionServiceImpl implements RegionService {

    private static final Logger logger = LoggerFactory.getLogger(RegionServiceImpl.class);

    @Autowired
    private RegionRepository regionRepository;


    /**
     * Devuelve un listado paginado de regiones.
     *
     * @param pageable paginación y ordenación
     * @return página de {@link RegionDTO}
     */
    @Override
    public Page<RegionDTO> list(Pageable pageable) {
        logger.info("Listing regions with pagination: {}", pageable);

        Page<RegionDTO> regions = regionRepository.findAll(pageable)
                .map(RegionMapper::toDTO);

        logger.info("Retrieved {} regions from a total of {}.",
                regions.getNumberOfElements(), regions.getTotalElements());

        return regions;
    }


    /**
     * Obtiene los datos necesarios para editar una región.
     *
     * @param id id de la región
     * @return DTO de edición
     * @throws ResourceNotFoundException si no existe la región
     */
    @Override
    public RegionUpdateDTO getForEdit(Long id) {
        logger.info("Retrieving region with id: {} for editing.", id);

        Region region = regionRepository.getRegionById(id)
                .orElseThrow(() -> {
                    logger.warn("Region with id: {} not found.", id);
                    return new ResourceNotFoundException("region", "id", id);
                });

        RegionUpdateDTO dto = RegionMapper.toUpdateDTO(region);

        logger.info("Retrieved region with id: {} for editing.", id);

        return dto;
    }


    /**
     * Crea una nueva región.
     * <p>
     * Regla principal:
     * <ul>
     *   <li>{@code code} debe ser único.</li>
     * </ul>
     *
     * @param dto datos del formulario
     * @throws DuplicateResourceException si el código ya existe
     */
    @Override
    public void create(RegionCreateDTO dto) {
        logger.info("Creating a new region with code: {} and name: {}.",
                dto.getCode(), dto.getName());

        if (regionRepository.existsRegionByCode(dto.getCode())) {
            logger.warn("Cannot create region. Code: {} already exists.", dto.getCode());
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = RegionMapper.toEntity(dto);

        regionRepository.insertRegion(region);

        logger.info("Region creation completed for id: {}", region.getId());
    }


    /**
     * Actualiza una región existente.
     * <p>
     * Reglas aplicadas:
     * <ul>
     *   <li>El {@code code} debe seguir siendo único (ignorando la propia entidad).</li>
     *   <li>La región debe existir.</li>
     * </ul>
     *
     * @param dto datos del formulario de edición
     * @throws DuplicateResourceException si el código ya lo usa otra región
     * @throws ResourceNotFoundException si no existe la región a actualizar
     */
    @Override
    public void update(RegionUpdateDTO dto) {
        logger.info("Updating region with id: {}", dto.getId());

        if (regionRepository.existsRegionByCodeAndNotId(dto.getCode(), dto.getId())) {
            logger.warn("Cannot update region with id: {}. Code: {} already exists.",
                    dto.getId(), dto.getCode());
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = regionRepository.getRegionById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("Region with id: {} not found.", dto.getId());
                    return new ResourceNotFoundException("region", "id", dto.getId());
                });

        RegionMapper.copyToExistingEntity(dto, region);

        regionRepository.updateRegion(region);

        logger.info("Region update completed for id: {}", region.getId());
    }


    /**
     * Elimina una región por id.
     *
     * @param id id de la región
     * @throws ResourceNotFoundException si no existe
     */
    @Override
    public void delete(Long id) {
        logger.info("Deleting region with id: {}", id);

        if (regionRepository.getRegionById(id).isEmpty()) {
            logger.warn("Cannot delete region. Region with id: {} not found.", id);
            throw new ResourceNotFoundException("region", "id", id);
        }

        regionRepository.deleteRegion(id);

        logger.info("Region deletion completed for id: {}", id);
    }


    /**
     * Devuelve el detalle de una región con sus provincias asociadas.
     * <p>
     * La transformación de la entidad a DTO se realiza dentro de la
     * transacción del servicio, permitiendo acceder a sus relaciones
     * aunque estén configuradas con carga perezosa (LAZY).
     *
     * @param id id de la región
     * @return DTO de detalle
     * @throws ResourceNotFoundException si no existe la región
     */
    @Override
    public RegionDetailDTO getDetail(Long id) {
        logger.info("Retrieving details for region with id: {}", id);

        Region region = regionRepository.getRegionById(id)
                .orElseThrow(() -> {
                    logger.warn("Region with id: {} not found.", id);
                    return new ResourceNotFoundException("region", "id", id);
                });

        RegionDetailDTO dto = RegionMapper.toDetailDTO(region);

        logger.info("Retrieved details for region with id: {}", id);

        return dto;
    }
}