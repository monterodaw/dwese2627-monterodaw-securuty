package org.iesalixar.daw2.dwese2627_ud04_examen.repositories;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    /**
     * Busca un rol por su nombre.
     *
     * @param name el nombre del rol a buscar.
     * @return un Optional que contiene el rol si se encuentra, o vacío si no existe.
     */
    Optional<Role> findByName(String name);

    /**
     * Busca todos los roles cuyos ids estén en la colección indicada.
     *
     * @param ids colección de identificadores de roles
     * @return lista de roles encontrados
     */
    List<Role> findAllByIdIn(Collection<Long> ids);

}
