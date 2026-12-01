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

/**
 * Implementación del servicio de Provinces.
 * <p>
 * Centraliza la lógica de negocio y los casos de uso relacionados con {@code Province}:
 * <ul>
 *   <li>Listado paginado.</li>
 *   <li>Alta / edición / borrado.</li>
 *   <li>Detalle con fetch de la región asociada para evitar problemas de carga perezosa.</li>
 *   <li>Regla de negocio: el {@code code} de Province debe ser único.</li>
 * </ul>
 *
 * Además, encapsula el acceso a datos mediante {@link ProvinceRepository} y {@link RegionRepository},
 * y transforma Entities ↔ DTOs usando {@link ProvinceMapper} y {@link RegionMapper}.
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
public class ProvinceServiceImpl implements ProvinceService {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceServiceImpl.class);

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private RegionRepository regionRepository;


    /**
     * Devuelve un listado paginado de provincias.
     *
     * @param pageable paginación y ordenación
     * @return página de {@link ProvinceDTO}
     */
    @Override
    public Page<ProvinceDTO> list(Pageable pageable) {
        logger.info("Listing provinces with pagination: {}", pageable);

        Page<ProvinceDTO> provinces = provinceRepository.findAll(pageable)
                .map(ProvinceMapper::toDTO);

        logger.info("Retrieved {} provinces from a total of {}.",
                provinces.getNumberOfElements(), provinces.getTotalElements());

        return provinces;
    }


    /**
     * Devuelve la lista de regiones disponibles para un select.
     * <p>
     * Se usa en formularios de alta/edición, y también para recargar el formulario
     * cuando hay errores de validación.
     *
     * @return lista de {@link RegionDTO}
     */
    @Override
    public List<RegionDTO> listRegionsForSelect() {
        logger.info("Listing all regions for province selection.");

        List<Region> listRegions = regionRepository.listAllRegions();

        List<RegionDTO> regions = RegionMapper.toDTOList(listRegions);

        logger.info("Retrieved {} regions for province selection.", regions.size());

        return regions;
    }


    /**
     * Obtiene los datos necesarios para editar una provincia.
     *
     * @param id id de la provincia
     * @return DTO de edición
     * @throws ResourceNotFoundException si no existe la provincia
     */
    @Override
    public ProvinceUpdateDTO getForEdit(Long id) {
        logger.info("Retrieving province with id: {} for editing.", id);

        Province province = provinceRepository.getProvinceById(id)
                .orElseThrow(() -> {
                    logger.warn("Province with id: {} not found.", id);
                    return new ResourceNotFoundException("province", "id", id);
                });

        ProvinceUpdateDTO dto = ProvinceMapper.toUpdateDTO(province);

        logger.info("Retrieved province with id: {} for editing.", id);

        return dto;
    }


    /**
     * Crea una nueva provincia.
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
    public void create(ProvinceCreateDTO dto) {
        logger.info("Creating a new province with code: {} and name: {}.",
                dto.getCode(), dto.getName());

        if (provinceRepository.existsProvinceByCode(dto.getCode())) {
            logger.warn("Cannot create province. Code: {} already exists.", dto.getCode());
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }

        Province province = ProvinceMapper.toEntity(dto);

        provinceRepository.insertProvince(province);

        logger.info("Province creation completed for id: {}", province.getId());
    }


    /**
     * Actualiza una provincia existente.
     * <p>
     * Reglas aplicadas:
     * <ul>
     *   <li>El {@code code} debe seguir siendo único (ignorando la propia entidad).</li>
     *   <li>La provincia debe existir.</li>
     * </ul>
     *
     * @param dto datos del formulario de edición
     * @throws DuplicateResourceException si el código ya lo usa otra provincia
     * @throws ResourceNotFoundException si no existe la provincia a actualizar
     */
    @Override
    public void update(ProvinceUpdateDTO dto) {
        logger.info("Updating province with id: {}", dto.getId());

        if (provinceRepository.existsProvinceByCodeAndNotId(dto.getCode(), dto.getId())) {
            logger.warn("Cannot update province with id: {}. Code: {} already exists.",
                    dto.getId(), dto.getCode());
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }

        Province province = provinceRepository.getProvinceById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("Province with id: {} not found.", dto.getId());
                    return new ResourceNotFoundException("province", "id", dto.getId());
                });

        ProvinceMapper.copyToExistingEntity(dto, province);

        provinceRepository.updateProvince(province);

        logger.info("Province update completed for id: {}", province.getId());
    }


    /**
     * Elimina una provincia por id.
     *
     * @param id id de la provincia
     * @throws ResourceNotFoundException si no existe
     */
    @Override
    public void delete(Long id) {
        logger.info("Deleting province with id: {}", id);

        if (provinceRepository.getProvinceById(id).isEmpty()) {
            logger.warn("Cannot delete province. Province with id: {} not found.", id);
            throw new ResourceNotFoundException("province", "id", id);
        }

        provinceRepository.deleteProvince(id);

        logger.info("Province deletion completed for id: {}", id);
    }


    /**
     * Devuelve el detalle de una provincia con su región asociada.
     * <p>
     * Se usa una consulta con {@code fetch} en el DAO para traer la región
     * en la misma consulta, evitando {@code LazyInitializationException}
     * si la vista/DTO necesita acceder a {@code province.getRegion()}.
     *
     * @param id id de la provincia
     * @return DTO de detalle
     * @throws ResourceNotFoundException si no existe la provincia
     */
    @Override
    public ProvinceDetailDTO getDetail(Long id) {
        logger.info("Retrieving details for province with id: {}", id);

        Province province = provinceRepository.getProvinceById(id)
                .orElseThrow(() -> {
                    logger.warn("Province with id: {} not found.", id);
                    return new ResourceNotFoundException("province", "id", id);
                });

        ProvinceDetailDTO dto = ProvinceMapper.toDetailDTO(province);

        logger.info("Retrieved details for province with id: {}", id);

        return dto;
    }
}