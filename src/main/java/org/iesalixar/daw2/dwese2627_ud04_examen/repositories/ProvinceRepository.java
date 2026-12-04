package org.iesalixar.daw2.dwese2627_ud04_examen.repositories;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Province;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProvinceRepository extends JpaRepository<Province, Long> {

    /**
     * Comprueba si existe una provincia con el código indicado.
     * Equivalente a: existsProvinceByCode(code).
     *
     * @param code código de la provincia
     * @return true si existe; false si no
     */
    boolean existsByCode(String code);

    /**
     * Comprueba si existe una provincia con el código indicado excluyendo un id.
     * Equivalente a: existsProvinceByCodeAndNotId(code, id).
     *
     * @param code código a comprobar
     * @param id id que se excluye (normalmente el que estás editando)
     * @return true si existe otra provincia con ese código; false si no
     */
    boolean existsByCodeAndIdNot(String code, Long id);

    /**
     * Busca por id.
     * Equivalente a: getProvinceById(id), pero usando Optional para evitar null.
     *
     * @param id identificador
     * @return Optional con la provincia si existe
     */
    @Override
    Optional<Province> findById(Long id);

    /**
     * Recupera una provincia por su id cargando también su región en la misma consulta
     * (left join fetch) para evitar LazyInitializationException al mapear a DTO.
     */
    @Query("select p from Province p left join fetch p.region where p.id = :id")
    Optional<Province> findByIdWithRegion(@Param("id") Long id);
}
