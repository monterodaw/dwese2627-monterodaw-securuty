package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.User;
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
 * Implementación de {@link UserDAO} usando {@link EntityManager}.
 * Gestiona las operaciones CRUD sobre la entidad {@code User},
 * incluyendo el listado paginado de usuarios.
 */
@Repository
@Transactional
// Indica que todos los métodos de esta clase deben ejecutarse dentro de una transacción.
// Si algún método lanza una excepción en tiempo de ejecución, la transacción se revierte automáticamente (rollback).
// Esto asegura la integridad de los datos: todas las operaciones dentro del método se confirman o se cancelan juntas.
public class UserDAOImpl implements UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAOImpl.class);

    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Lista todos los usuarios de la base de datos.
     * @return Lista de usuarios.
     */
    @Override
    public List<User> listAllUsers() {
        logger.info("Listing all users from the database.");
        String hql = "SELECT u FROM User u";
        List<User> users = entityManager.createQuery(hql, User.class).getResultList();
        logger.info("Retrieved {} users from the database.", users.size());
        return users;
    }


    /**
     * Lista los usuarios de la base de datos de forma paginada,
     * aplicando la ordenación solicitada.
     *
     * @param pageable Objeto que contiene la información de paginación y ordenación.
     * @return Página de usuarios.
     */
    @Override
    public Page<User> findAll(Pageable pageable) {
        logger.info("Listing users with pagination and sorting: {}", pageable);

        String hql = "SELECT u FROM User u";

        // Construimos la cláusula ORDER BY a partir de la ordenación solicitada.
        List<String> orders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {

            // Validamos las propiedades permitidas para la ordenación.
            String property = switch (order.getProperty()) {
                case "id" -> "u.id";
                case "email" -> "u.email";
                case "passwordHash" -> "u.passwordHash";
                case "active" -> "u.active";
                case "accountNonLocked" -> "u.accountNonLocked";
                case "lastPasswordChange" -> "u.lastPasswordChange";
                case "passwordExpiresAt" -> "u.passwordExpiresAt";
                case "failedLoginAttempts" -> "u.failedLoginAttempts";
                case "emailVerified" -> "u.emailVerified";
                case "mustChangePassword" -> "u.mustChangePassword";
                default -> throw new IllegalArgumentException(
                        "Invalid sorting property: " + order.getProperty());
            };

            orders.add(property + (order.isAscending() ? " ASC" : " DESC"));
        }

        // Añadimos el ID para garantizar una ordenación estable.
        if (pageable.getSort().getOrderFor("id") == null) {
            orders.add("u.id ASC");
        }

        hql += " ORDER BY " + String.join(", ", orders);

        logger.info("Executing HQL query: {}", hql);

        // Creamos la consulta de recuperación de usuarios.
        TypedQuery<User> query = entityManager.createQuery(hql, User.class);

        // Aplicamos la paginación a la consulta.
        if (pageable.isPaged()) {
            query.setFirstResult(Math.toIntExact(pageable.getOffset()));
            query.setMaxResults(pageable.getPageSize());
        }

        List<User> users = query.getResultList();

        // Obtenemos el número total de usuarios de la base de datos.
        String countHql = "SELECT COUNT(u) FROM User u";

        Long total = entityManager.createQuery(countHql, Long.class)
                .getSingleResult();

        logger.info("Retrieved {} users from a total of {}.", users.size(), total);

        // Construimos y devolvemos la página de resultados.
        return new PageImpl<>(users, pageable, total);
    }


    /**
     * Inserta un nuevo usuario en la base de datos.
     * @param user Usuario a insertar.
     */
    @Override
    public void insertUser(User user) {
        logger.info("Inserting user with email: {}", user.getEmail());
        entityManager.persist(user);
        logger.info("Inserted user with ID: {}", user.getId());
    }


    /**
     * Actualiza un usuario existente en la base de datos.
     * @param user Usuario a actualizar (debe incluir id).
     */
    @Override
    public void updateUser(User user) {
        logger.info("Updating user with id: {}", user.getId());
        entityManager.merge(user);
        logger.info("Updated user with id: {}", user.getId());
    }


    /**
     * Elimina un usuario de la base de datos.
     * @param id ID del usuario a eliminar.
     */
    @Override
    public void deleteUser(Long id) {
        logger.info("Deleting user with id: {}", id);
        User user = entityManager.find(User.class, id);

        if (user != null) {
            entityManager.remove(user);
            logger.info("Deleted user with id: {}", id);
        } else {
            logger.warn("User with id: {} not found.", id);
        }
    }


    /**
     * Recupera un usuario por su ID.
     * @param id ID del usuario a recuperar.
     * @return Optional con el usuario encontrado o vacío si no existe.
     */
    @Override
    public Optional<User> getUserById(Long id) {
        logger.info("Retrieving user by id: {}", id);
        User user = entityManager.find(User.class, id);

        if (user != null) {
            logger.info("User retrieved: {} - {}", user.getId(), user.getEmail());
        } else {
            logger.warn("No user found with id: {}", id);
        }

        return Optional.ofNullable(user);
    }


    /**
     * Verifica si existe un usuario con el username indicado,
     * ignorando mayúsculas y minúsculas.
     * @param username Nombre de usuario a comprobar.
     * @return true si existe, false en caso contrario.
     */
    @Override
    public boolean existsUserByUsername(String username) {
        logger.info("Checking if user with username: {} exists", username);

        String hql = "SELECT COUNT(u) FROM User u WHERE UPPER(u.email) = UPPER(:username)";

        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("username", username)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("User with username: {} exists: {}", username, exists);

        return exists;
    }


    /**
     * Verifica si existe un usuario con el username indicado,
     * excluyendo el usuario con el ID proporcionado.
     * @param username Nombre de usuario a comprobar.
     * @param id ID a excluir en la verificación.
     * @return true si existe otro usuario con ese username, false en caso contrario.
     */
    @Override
    public boolean existsUserByUsernameAndNotId(String username, Long id) {
        logger.info("Checking if user with username: {} exists excluding id: {}", username, id);

        String hql = "SELECT COUNT(u) FROM User u WHERE UPPER(u.email) = UPPER(:username) AND u.id != :id";

        Long count = entityManager.createQuery(hql, Long.class)
                .setParameter("username", username)
                .setParameter("id", id)
                .getSingleResult();

        boolean exists = count != null && count > 0;

        logger.info("User with username: {} exists excluding id {}: {}", username, id, exists);

        return exists;
    }

    /**
     * Recupera un usuario por su email, ignorando mayúsculas y minúsculas.
     * El email se corresponde con el atributo username de la entidad User.
     * @param email Email del usuario a recuperar.
     * @return Optional con el usuario encontrado o vacío si no existe.
     */
    @Override
    public Optional<User> findByEmail(String email) {
        logger.info("Retrieving user by email.");

        String hql = "SELECT u FROM User u WHERE UPPER(u.email) = UPPER(:email)";

        List<User> users = entityManager.createQuery(hql, User.class)
                .setParameter("email", email)
                .getResultList();

        Optional<User> user = users.stream().findFirst();

        if (user.isPresent()) {
            logger.info("User retrieved with id: {}", user.get().getId());
        } else {
            logger.warn("No user found with the specified email.");
        }

        return user;
    }
}