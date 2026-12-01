package org.iesalixar.daw2.dwese2627_ud04_examen.repositories;


import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Region;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegionRepository extends JpaRepository<Region, Long> {


    // Listados
    List<Region> listAllRegions();
    Page<Region> findAll(Pageable pageable);

    // CRUD
    void insertRegion(Region region);
    void updateRegion(Region region);
    void deleteRegion(Long id);
    Optional<Region> getRegionById(Long id);

    // Comprobaciones de existencia
    boolean existsRegionByCode(String code);
    boolean existsRegionByCodeAndNotId(String code, Long id);

}
