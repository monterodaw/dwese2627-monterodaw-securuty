package org.iesalixar.daw2.dwese2627_ud04_examen.daos;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Province;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProvinceDAO {

    // Listados
    List<Province> listAllProvinces();
    Page<Province> findAll(Pageable pageable);

    // CRUD
    void insertProvince(Province province);
    void updateProvince(Province province);
    void deleteProvince(Long id);
    Optional<Province> getProvinceById(Long id);

    // Comprobaciones de existencia
    boolean existsProvinceByCode(String code);
    boolean existsProvinceByCodeAndNotId(String code, Long id);
}