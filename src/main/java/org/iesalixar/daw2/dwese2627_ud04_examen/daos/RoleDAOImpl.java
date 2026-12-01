package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/**
 * Implementación de {@link RoleDAO} usando {@link EntityManager}.
 * Gestiona las operaciones de consulta sobre la entidad {@code Role},
 * permitiendo recuperar todos los roles o un conjunto de roles por sus IDs.
 */
@Repository
@Transactional
// Indica que todos los métodos de esta clase deben ejecutarse dentro de una transacción.
// Si algún método lanza una excepción en tiempo de ejecución, la transacción se revierte automáticamente (rollback).
// Esto asegura la integridad de los datos: todas las operaciones dentro del método se confirman o se cancelan juntas.
public class RoleDAOImpl implements RoleDAO {

    private static final Logger logger = LoggerFactory.getLogger(RoleDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Lista todos los roles de la base de datos.
     * @return Lista de roles.
     */
    @Override
    public List<Role> listAllRoles() {
        logger.info("Listing all roles from the database.");

        String hql = "SELECT r FROM Role r";

        List<Role> roles = entityManager.createQuery(hql, Role.class)
                .getResultList();

        logger.info("Retrieved {} roles from the database.", roles.size());

        return roles;
    }


    /**
     * Recupera todos los roles cuyos IDs se encuentran
     * en la colección de identificadores proporcionada.
     * @param ids Colección de IDs de los roles a recuperar.
     * @return Lista de roles encontrados.
     */
    @Override
    public List<Role> findAllByIdIn(Collection<Long> ids) {
        logger.info("Retrieving roles with IDs: {}", ids);

        // Si no se han proporcionado identificadores, devolvemos una lista vacía.
        if (ids == null || ids.isEmpty()) {
            logger.warn("No role IDs provided.");
            return List.of();
        }

        String hql = "SELECT r FROM Role r WHERE r.id IN :ids";

        List<Role> roles = entityManager.createQuery(hql, Role.class)
                .setParameter("ids", ids)
                .getResultList();

        logger.info("Retrieved {} roles from the database.", roles.size());

        return roles;
    }
}