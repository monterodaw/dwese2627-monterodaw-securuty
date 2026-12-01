package org.iesalixar.daw2.dwese2627_ud04_examen.repositories;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Role;

import java.util.Collection;
import java.util.List;

public interface RoleRepository {

    List<Role> listAllRoles();
    List<Role> findAllByIdIn(Collection<Long> ids);

}