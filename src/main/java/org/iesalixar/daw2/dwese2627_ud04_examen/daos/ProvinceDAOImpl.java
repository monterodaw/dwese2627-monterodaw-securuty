package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Province;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

/**
 * Implementación de {@link ProvinceDAO} usando {@link EntityManager}.
 * Gestiona las operaciones CRUD sobre la entidad {@code Province},
 * incluyendo la recuperación de la entidad asociada {@code Region}
 * y el listado paginado de provincias.
 */
@Repository
@Transactional
// Indica que todos los métodos de esta clase deben ejecutarse dentro de una transacción.
// Si algún método lanza una excepción en tiempo de ejecución, la transacción se revierte automáticamente (rollback).
// Esto asegura la integridad de los datos: todas las operaciones dentro del método se confirman o se cancelan juntas.
public class ProvinceDAOImpl implements ProvinceDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Lista todas las provincias de la base de datos (con su región asociada).
     * @return Lista de provincias con regiones.
     */
    @Override
    public List<Province> listAllProvinces() {
        logger.info("Listing all provinces with their regions from the database.");
        String hql = "SELECT p FROM Province p LEFT JOIN FETCH p.region";
        List<Province> provinces = entityManager.createQuery(hql, Province.class).getResultList();
        logger.info("Retrieved {} provinces from the database.", provinces.size());
        return provinces;
    }


    /**
     * Lista las provincias de la base de datos de forma paginada,
     * incluyendo su región asociada y aplicando la ordenación solicitada.
     * @param pageable Objeto que contiene la información de paginación y ordenación.
     * @return Página de provincias con sus regiones.
     */
    @Override
    public Page<Province> findAll(Pageable pageable) {
        logger.info("Listing provinces with pagination and sorting: {}", pageable);

        String hql = "SELECT p FROM Province p LEFT JOIN FETCH p.region r";

        // Construimos la cláusula ORDER BY a partir de la ordenación solicitada.
        List<String> orders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {

            // Validamos las propiedades permitidas para la ordenación.
            String property = switch (order.getProperty()) {
                case "id" -> "p.id";
                case "code" -> "p.code";
                case "name" -> "p.name";
                case "region.name" -> "r.name";
                default -> throw new IllegalArgumentException(
                        "Invalid sorting property: " + order.getProperty());
            };

            orders.add(property + (order.isAscending() ? " ASC" : " DESC"));
        }

        // Añadimos el ID para garantizar una ordenación estable.
        if (pageable.getSort().getOrderFor("id") == null) {
            orders.add("p.id ASC");
        }

        hql += " ORDER BY " + String.join(", ", orders);

        // Creamos la consulta de recuperación de provincias.
        TypedQuery<Province> query = entityManager.createQuery(hql, Province.class);

        // Aplicamos la paginación a la consulta.
        if (pageable.isPaged()) {
            query.setFirstResult(Math.toIntExact(pageable.getOffset()));
            query.setMaxResults(pageable.getPageSize());
        }

        List<Province> provinces = query.getResultList();

        // Obtenemos el número total de provincias de la base de datos.
        String countHql = "SELECT COUNT(p) FROM Province p";
        Long total = entityManager.createQuery(countHql, Long.class).getSingleResult();

        logger.info("Retrieved {} provinces from a total of {}.", provinces.size(), total);

        // Construimos y devolvemos la página de resultados.
        return new PageImpl<>(provinces, pageable, total);
    }


    /**
     * Inserta una nueva provincia en la base de datos.
     * @param province Provincia a insertar (debe incluir región con id).
     */
    @Override
    public void insertProvince(Province province) {
        logger.info("Inserting province with code: {}, name: {}, regionId: {}",
                province.getCode(),
                province.getName(),
                province.getRegion() != null ? province.getRegion().getId() : null
        );
        entityManager.persist(province);
        logger.info("Inserted province with ID: {}", province.getId());
    }


    /**
     * Actualiza una provincia existente en la base de datos.
     * @param province Provincia a actualizar (debe incluir id y región con id).
     */
    @Override
    public void updateProvince(Province province) {
        logger.info("Updating province with id: {}", province.getId());
        entityManager.merge(province);
        logger.info("Updated province with id: {}", province.getId());
    }


    /**
     * Elimina una provincia de la base de datos.
     * @param id ID de la provincia a eliminar.
     */
    @Override
    public void deleteProvince(Long id) {
        logger.info("Deleting province with id: {}", id);
        Province province = entityManager.find(Province.class, id);
        if (province != null) {
            entityManager.remove(province);
            logger.info("Deleted province with id: {}", id);
        } else {
            logger.warn("Province with id: {} not found.", id);
        }
    }


    /**
     * Recupera una provincia por su ID (incluyendo su región).
     * @param id ID de la provincia a recuperar.
     * @return Optional con la provincia encontrada o vacío si no existe.
     */
    @Override
    public Optional<Province> getProvinceById(Long id) {
        logger.info("Retrieving province by id: {}", id);

        String hql = "SELECT p FROM Province p LEFT JOIN FETCH p.region WHERE p.id = :id";

        List<Province> provinces = entityManager.createQuery(hql, Province.class)
                .setParameter("id", id)
                .getResultList();

        Optional<Province> province = provinces.stream().findFirst();

        if (province.isPresent()) {
            logger.info("Province retrieved: {} - {}",
                    province.get().getCode(),
                    province.get().getName());
        } else {
            logger.warn("No province found with id: {}", id);
        }

        return province;
    }


    /**
     * Verifica si existe una provincia con el código especificado.
     * @param code Código de la provincia a verificar.
     * @return true si existe, false en caso contrario.
     */
    @Override
    public boolean existsProvinceByCode(String code) {
        logger.info("Checking if province with code: {} exists", code);
        String hql = "SELECT COUNT(p) FROM Province p WHERE UPPER(p.code) = :code";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("code", code.toUpperCase())
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("Province with code: {} exists: {}", code, exists);

        return exists;
    }


    /**
     * Verifica si existe una provincia con el código especificado,
     * excluyendo una provincia con un ID específico.
     * @param code Código de la provincia a verificar.
     * @param id ID de la provincia a excluir.
     * @return true si existe otra provincia con ese código, false en caso contrario.
     */
    @Override
    public boolean existsProvinceByCodeAndNotId(String code, Long id) {
        logger.info("Checking if province with code: {} exists excluding id: {}", code, id);
        String hql = "SELECT COUNT(p) FROM Province p WHERE UPPER(p.code) = :code AND p.id != :id";
        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("code", code.toUpperCase())
                .setParameter("id", id)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("Province with code: {} exists excluding id {}: {}", code, id, exists);

        return exists;
    }
}