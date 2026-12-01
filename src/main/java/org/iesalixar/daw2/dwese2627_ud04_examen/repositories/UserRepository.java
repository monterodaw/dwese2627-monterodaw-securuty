package org.iesalixar.daw2.dwese2627_ud04_examen.repositories;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    // Listados
    List<User> listAllUsers();
    Page<User> findAll(Pageable pageable);

    // CRUD
    void insertUser(User user);
    void updateUser(User user);
    void deleteUser(Long id);
    Optional<User> getUserById(Long id);
    Optional<User> findByEmail(String email);

    // Comprobaciones de existencia
    boolean existsUserByUsername(String username);
    boolean existsUserByUsernameAndNotId(String username, Long id);

}