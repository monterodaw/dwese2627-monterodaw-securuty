package org.iesalixar.daw2.dwese2627_ud04_examen.repositories;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.UserProfile;

import java.util.Optional;

public interface UserProfileRepository {

    Optional<UserProfile> findByUserId(Long userId);
    void save(UserProfile profile);
    boolean existsUserProfileByUserId(Long userId);

}