package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementación de {@link UserProfileDAO} usando {@link EntityManager}.
 * Gestiona las operaciones de recuperación, inserción y actualización
 * del perfil asociado a un usuario.
 *
 * La entidad UserProfile comparte su clave primaria con la entidad User.
 */
@Repository
@Transactional
public class UserProfileDAOImpl implements UserProfileDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Obtiene el perfil asociado a un usuario por su ID.
     *
     * @param userId ID del usuario (coincide con la PK de UserProfile).
     * @return Optional con el perfil encontrado o vacío si no existe.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<UserProfile> findByUserId(Long userId) {
        logger.info("Retrieving user profile for user with id: {}", userId);

        if (userId == null) {
            logger.warn("Cannot retrieve user profile with null user id.");
            return Optional.empty();
        }

        // La clave primaria de UserProfile coincide con el ID del usuario.
        UserProfile profile = entityManager.find(UserProfile.class, userId);

        if (profile != null) {
            logger.info("User profile retrieved for user with id: {}", userId);
        } else {
            logger.info("No user profile found for user with id: {}", userId);
        }

        return Optional.ofNullable(profile);
    }


    /**
     * Inserta o actualiza el perfil según exista ya en la base de datos.
     *
     * Si el perfil no existe, utiliza persist().
     * Si el perfil ya existe, utiliza merge().
     *
     * @param profile Perfil del usuario a guardar.
     */
    @Override
    public void save(UserProfile profile) {

        if (profile == null) {
            logger.warn("Cannot save a null user profile.");
            return;
        }

        Long userId = profile.getUser().getId();

        logger.info("Saving user profile for user with id: {}", userId);

        if (profile.getId() == null ||
                !existsUserProfileByUserId(profile.getId())) {

            // Caso INSERT: nuevo perfil.
            logger.info("Inserting new user profile for user with id: {}", userId);

            entityManager.persist(profile);

        } else {

            // Caso UPDATE: perfil ya existente.
            logger.info("Updating existing user profile for user with id: {}", userId);

            entityManager.merge(profile);
        }

        logger.info("User profile save operation completed for user with id: {}", userId);
    }


    /**
     * Indica si existe un perfil asociado al usuario dado.
     *
     * @param userId ID del usuario.
     * @return true si existe un perfil para ese usuario,
     *         false en caso contrario.
     */
    @Override
    @Transactional(readOnly = true)
    public boolean existsUserProfileByUserId(Long userId) {
        logger.info("Checking if user profile exists for user with id: {}", userId);

        if (userId == null) {
            logger.warn("Cannot check user profile existence with null user id.");
            return false;
        }

        String hql = "SELECT COUNT(up) FROM UserProfile up WHERE up.id = :userId";

        TypedQuery<Long> query = entityManager.createQuery(hql, Long.class);

        query.setParameter("userId", userId);

        Long count = query.getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("User profile for user with id: {} exists: {}", userId, exists);

        return exists;
    }
}