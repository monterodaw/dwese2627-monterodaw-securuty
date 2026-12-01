package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import jakarta.transaction.Transactional;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Role;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.User;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.dwese2627_ud04_examen.repositories.UserRepository;
import org.iesalixar.daw2.dwese2627_ud04_examen.repositories.RoleRepository;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserCreateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserDetailDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserUpdateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

/**
 * Implementación del servicio de Users.
 * <p>
 * Centraliza la lógica de negocio y los casos de uso relacionados con {@code User}:
 * <ul>
 *   <li>Listado paginado.</li>
 *   <li>Alta / edición / borrado.</li>
 *   <li>Detalle del usuario con sus roles asociados.</li>
 *   <li>Regla de negocio: el email del usuario debe ser único.</li>
 *   <li>Asignación de roles a los usuarios.</li>
 *   <li>Aplicación de la política de caducidad de contraseñas.</li>
 * </ul>
 *
 * Además, encapsula el acceso a datos mediante {@link UserRepository} y {@link RoleRepository},
 * y transforma Entities ↔ DTOs usando {@link UserMapper}.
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
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    // Política de caducidad de contraseña expresada en días.
    private static final int PASSWORD_EXPIRY_DAYS = 90;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;


    /**
     * Devuelve un listado paginado de usuarios.
     *
     * @param pageable paginación y ordenación
     * @return página de {@link UserDTO}
     */
    @Override
    public Page<UserDTO> list(Pageable pageable) {
        logger.info("Listing users with pagination: {}", pageable);

        Page<UserDTO> users = userRepository.findAll(pageable).map(UserMapper::toDTO);

        logger.info("Retrieved {} users from a total of {}.",
                users.getNumberOfElements(), users.getTotalElements());

        return users;
    }


    /**
     * Devuelve la lista de roles disponibles para un select.
     * <p>
     * Se usa en formularios de alta/edición, y también para recargar
     * el formulario cuando hay errores de validación.
     *
     * @return lista de roles
     */
    @Override
    public List<Role> listAllRoles() {
        logger.info("Listing all roles for user selection.");

        List<Role> roles = roleRepository.listAllRoles();

        logger.info("Retrieved {} roles for user selection.", roles.size());

        return roles;
    }


    /**
     * Obtiene los datos necesarios para editar un usuario.
     *
     * @param id id del usuario
     * @return DTO de edición
     * @throws ResourceNotFoundException si no existe el usuario
     */
    @Override
    public UserUpdateDTO getForEdit(Long id) {
        logger.info("Retrieving user with id: {} for editing.", id);

        User user = userRepository.getUserById(id)
                .orElseThrow(() -> {
                    logger.warn("User with id: {} not found.", id);
                    return new ResourceNotFoundException("user", "id", id);
                });

        return UserMapper.toUpdateDTO(user);
    }


    /**
     * Crea un nuevo usuario.
     * <p>
     * Reglas principales:
     * <ul>
     *   <li>El email debe ser único.</li>
     *   <li>Se aplica la política de caducidad de contraseña.</li>
     *   <li>Se asignan los roles seleccionados en el formulario.</li>
     * </ul>
     *
     * @param dto datos del formulario
     * @throws DuplicateResourceException si el email ya existe
     */
    @Override
    public void create(UserCreateDTO dto) {
        logger.info("Creating a new user.");

        if (userRepository.existsUserByUsername(dto.getEmail())) {
            logger.warn("Cannot create user: email already exists.");
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        // Aplicamos la política de caducidad de contraseña.
        applyPasswordExpiryPolicy(dto);

        // Recuperamos los roles seleccionados en el formulario.
        HashSet<Role> roles = new HashSet<>(roleRepository.findAllByIdIn(dto.getRoleIds()));

        logger.info("Retrieved {} roles for the new user.", roles.size());

        // Transformamos el DTO en una entidad incluyendo sus roles.
        User user = UserMapper.toEntity(dto, roles);

        userRepository.insertUser(user);

        logger.info("User creation completed for id: {}", user.getId());
    }


    /**
     * Actualiza un usuario existente.
     * Reglas aplicadas:
     * <ul>
     *   <li>El email debe seguir siendo único (ignorando la propia entidad).</li>
     *   <li>El usuario debe existir.</li>
     *   <li>Se aplica la política de caducidad de contraseña.</li>
     *   <li>Se actualizan los roles seleccionados en el formulario.</li>
     * </ul>
     *
     * @param dto datos del formulario de edición
     * @throws DuplicateResourceException si el email ya lo usa otro usuario
     * @throws ResourceNotFoundException si no existe el usuario a actualizar
     */
    @Override
    public void update(UserUpdateDTO dto) {
        logger.info("Updating user with id: {}", dto.getId());

        if (userRepository.existsUserByUsernameAndNotId(dto.getEmail(), dto.getId())) {
            logger.warn("Cannot update user with id: {}. Email already exists.", dto.getId());
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        User user = userRepository.getUserById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("User with id: {} not found.", dto.getId());
                    return new ResourceNotFoundException("user", "id", dto.getId());
                });

        // Aplicamos la política de caducidad de contraseña.
        applyPasswordExpiryPolicy(dto);

        // Recuperamos los roles seleccionados en el formulario.
        HashSet<Role> roles = new HashSet<>(roleRepository.findAllByIdIn(dto.getRoleIds()));

        logger.info("Retrieved {} roles for user with id: {}", roles.size(), dto.getId());

        // Actualizamos los datos de la entidad existente.
        UserMapper.copyToExistingEntity(dto, user, roles);

        userRepository.updateUser(user);

        logger.info("User update completed for id: {}", user.getId());
    }


    /**
     * Elimina un usuario por id.
     *
     * @param id id del usuario
     * @throws ResourceNotFoundException si no existe
     */
    @Override
    public void delete(Long id) {
        logger.info("Deleting user with id: {}", id);

        if (userRepository.getUserById(id).isEmpty()) {
            logger.warn("Cannot delete user. User with id: {} not found.", id);
            throw new ResourceNotFoundException("user", "id", id);
        }

        userRepository.deleteUser(id);

        logger.info("User deletion completed for id: {}", id);
    }


    /**
     * Devuelve el detalle de un usuario con sus roles asociados.
     *
     * @param id id del usuario
     * @return DTO de detalle
     * @throws ResourceNotFoundException si no existe el usuario
     */
    @Override
    public UserDetailDTO getDetail(Long id) {
        logger.info("Retrieving details for user with id: {}", id);

        User user = userRepository.getUserById(id)
                .orElseThrow(() -> {
                    logger.warn("User with id: {} not found.", id);
                    return new ResourceNotFoundException("user", "id", id);
                });

        return UserMapper.toDetailDTO(user);
    }


    /**
     * Aplica la política de caducidad de contraseña al DTO de creación.
     * <p>
     * Reglas aplicadas:
     * <ul>
     *   <li>Si {@code lastPasswordChange} es null, se establece a {@code now()}.</li>
     *   <li>Se calcula {@code passwordExpiresAt} sumando PASSWORD_EXPIRY_DAYS.</li>
     * </ul>
     *
     * @param dto DTO de creación del usuario
     */
    private void applyPasswordExpiryPolicy(UserCreateDTO dto) {
        logger.debug("Applying password expiry policy to user creation.");

        LocalDateTime lastPasswordChange = dto.getLastPasswordChange();

        if (lastPasswordChange == null) {
            lastPasswordChange = LocalDateTime.now();
            dto.setLastPasswordChange(lastPasswordChange);
        }

        dto.setPasswordExpiresAt(lastPasswordChange.plusDays(PASSWORD_EXPIRY_DAYS));
    }


    /**
     * Aplica la política de caducidad de contraseña al DTO de edición.
     *
     * @param dto DTO de edición del usuario
     */
    private void applyPasswordExpiryPolicy(UserUpdateDTO dto) {
        logger.debug("Applying password expiry policy to user with id: {}", dto.getId());

        LocalDateTime lastPasswordChange = dto.getLastPasswordChange();

        if (lastPasswordChange == null) {
            lastPasswordChange = LocalDateTime.now();
            dto.setLastPasswordChange(lastPasswordChange);
        }

        dto.setPasswordExpiresAt(lastPasswordChange.plusDays(PASSWORD_EXPIRY_DAYS));
    }
}