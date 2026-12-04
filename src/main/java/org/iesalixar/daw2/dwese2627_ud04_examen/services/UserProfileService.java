package org.iesalixar.daw2.dwese2627_ud04_examen.services;


import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UserProfileFormDTO;
import org.springframework.web.multipart.MultipartFile;

public interface UserProfileService {

    UserProfileFormDTO getFormByEmail(String email);

    void updateProfile(String email,UserProfileFormDTO profileDto, MultipartFile profileImageFile);
}
