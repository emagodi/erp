package zw.co.bamlo.erp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import zw.co.bamlo.erp.entities.Material;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByCode(String code);
    Optional<Material> findByName(String name);
    Page<Material> findAll(Pageable pageable);

}
