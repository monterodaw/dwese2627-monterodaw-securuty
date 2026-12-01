package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.UserProfile;

import java.util.Optional;

public interface UserProfileDAO {

    Optional<UserProfile> findByUserId(Long userId);
    void save(UserProfile profile);
    boolean existsUserProfileByUserId(Long userId);

}