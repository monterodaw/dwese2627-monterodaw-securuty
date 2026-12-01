package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

/**
 * Implementación de {@link RegionDAO} usando {@link EntityManager}.
 * Gestiona las operaciones CRUD sobre la entidad {@code Region},
 * incluyendo el listado paginado de regiones.
 */
@Repository // Anotación que marca esta clase como un componente que gestiona la persistencia.
@Transactional
// Indica que todos los métodos de esta clase deben ejecutarse dentro de una transacción.
// Si algún método lanza una excepción en tiempo de ejecución, la transacción se revierte automáticamente (rollback).
// Esto asegura la integridad de los datos: todas las operaciones dentro del método se confirman o se cancelan juntas.
public class RegionDAOImpl implements RegionDAO {

    // Logger para registrar eventos importantes en el DAO
    private static final Logger logger = LoggerFactory.getLogger(RegionDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Lista todas las regiones de la base de datos.
     * @return Lista de regiones.
     */
    @Override
    public List<Region> listAllRegions() {
        logger.info("Listing all regions from the database.");
        String hql = "SELECT r FROM Region r";
        List<Region> regions = entityManager.createQuery(hql, Region.class).getResultList();
        logger.info("Retrieved {} regions from the database.", regions.size());
        return regions;
    }


    /**
     * Lista las regiones de la base de datos de forma paginada,
     * aplicando la ordenación solicitada.
     * @param pageable Objeto que contiene la información de paginación y ordenación.
     * @return Página de regiones.
     */
    @Override
    public Page<Region> findAll(Pageable pageable) {
        logger.info("Listing regions with pagination and sorting: {}", pageable);

        String hql = "SELECT r FROM Region r";

        // Construimos la cláusula ORDER BY a partir de la ordenación solicitada.
        List<String> orders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {

            // Validamos las propiedades permitidas para la ordenación.
            String property = switch (order.getProperty()) {
                case "id" -> "r.id";
                case "code" -> "r.code";
                case "name" -> "r.name";
                default -> throw new IllegalArgumentException(
                        "Invalid sorting property: " + order.getProperty());
            };

            orders.add(property + (order.isAscending() ? " ASC" : " DESC"));
        }

        // Añadimos el ID para garantizar una ordenación estable.
        if (pageable.getSort().getOrderFor("id") == null) {
            orders.add("r.id ASC");
        }

        hql += " ORDER BY " + String.join(", ", orders);

        // Creamos la consulta de recuperación de regiones.
        TypedQuery<Region> query = entityManager.createQuery(hql, Region.class);

        // Aplicamos la paginación a la consulta.
        if (pageable.isPaged()) {
            query.setFirstResult(Math.toIntExact(pageable.getOffset()));
            query.setMaxResults(pageable.getPageSize());
        }

        List<Region> regions = query.getResultList();

        // Obtenemos el número total de regiones de la base de datos.
        String countHql = "SELECT COUNT(r) FROM Region r";
        Long total = entityManager.createQuery(countHql, Long.class).getSingleResult();

        logger.info("Retrieved {} regions from a total of {}.", regions.size(), total);

        // Construimos y devolvemos la página de resultados.
        return new PageImpl<>(regions, pageable, total);
    }


    /**
     * Inserta una nueva región en la base de datos.
     * @param region Región a insertar.
     */
    @Override
    public void insertRegion(Region region) {
        logger.info("Inserting region with code: {} and name: {}", region.getCode(), region.getName());
        entityManager.persist(region);
        logger.info("Inserted region with ID: {}", region.getId());
    }


    /**
     * Actualiza una región existente en la base de datos.
     * @param region Región a actualizar.
     */
    @Override
    public void updateRegion(Region region) {
        logger.info("Updating region with id: {}", region.getId());
        entityManager.merge(region);
        logger.info("Updated region with id: {}", region.getId());
    }


    /**
     * Elimina una región de la base de datos.
     * @param id ID de la región a eliminar.
     */
    @Override
    public void deleteRegion(Long id) {
        logger.info("Deleting region with id: {}", id);
        Region region = entityManager.find(Region.class, id);
        if (region != null) {
            entityManager.remove(region);
            logger.info("Deleted region with id: {}", id);
        } else {
            logger.warn("Region with id: {} not found.", id);
        }
    }


    /**
     * Recupera una región por su ID.
     * @param id ID de la región a recuperar.
     * @return Optional con la región encontrada o vacío si no existe.
     */
    @Override
    public Optional<Region> getRegionById(Long id) {
        logger.info("Retrieving region by id: {}", id);
        Region region = entityManager.find(Region.class, id);

        if (region != null) {
            logger.info("Region retrieved: {} - {}", region.getCode(), region.getName());
        } else {
            logger.warn("No region found with id: {}", id);
        }

        return Optional.ofNullable(region);
    }


    /**
     * Verifica si una región con el código especificado ya existe en la base de datos.
     * @param code El código de la región a verificar.
     * @return true si una región con el código ya existe, false de lo contrario.
     */
    @Override
    public boolean existsRegionByCode(String code) {
        String hql = "SELECT COUNT(r) FROM Region r WHERE UPPER(r.code) = :code";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("code", code.toUpperCase())
                .getSingleResult();
        boolean exists = count != null && count > 0;
        logger.info("Region with code: {} exists: {}", code, exists);
        return exists;
    }


    /**
     * Verifica si una región con el código especificado ya existe en la base de datos,
     * excluyendo una región con un ID específico.
     * @param code El código de la región a verificar.
     * @param id El ID de la región a excluir de la verificación.
     * @return true si una región con el código ya existe (y no es la región con el ID dado),
     *         false de lo contrario.
     */
    @Override
    public boolean existsRegionByCodeAndNotId(String code, Long id) {
        logger.info("Checking if region with code: {} exists excluding id: {}", code, id);
        String hql = "SELECT COUNT(r) FROM Region r WHERE UPPER(r.code) = :code AND r.id != :id";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("code", code.toUpperCase())
                .setParameter("id", id)
                .getSingleResult();
        boolean exists = count != null && count > 0;
        logger.info("Region with code: {} exists excluding id {}: {}", code, id, exists);
        return exists;
    }
}