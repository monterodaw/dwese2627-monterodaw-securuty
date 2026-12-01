package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProvinceService {

    Page<ProvinceDTO> list(Pageable pageable);

    List<RegionDTO> listRegionsForSelect();

    ProvinceUpdateDTO getForEdit(Long id);

    void create(ProvinceCreateDTO dto);

    void update(ProvinceUpdateDTO dto);

    void delete(Long id);

    ProvinceDetailDTO getDetail(Long id);
}
