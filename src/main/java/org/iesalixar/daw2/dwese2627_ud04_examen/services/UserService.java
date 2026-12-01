package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Role;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserCreateDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserDetailDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    Page<UserDTO> list(Pageable pageable);

    List<Role> listAllRoles();

    UserUpdateDTO getForEdit(Long id);

    void create(UserCreateDTO dto);

    void update(UserUpdateDTO dto);

    void delete(Long id);

    UserDetailDTO getDetail(Long id);
}
