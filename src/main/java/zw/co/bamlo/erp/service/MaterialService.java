package zw.co.bamlo.erp.service;


import org.springframework.data.domain.Page;
import zw.co.bamlo.erp.entities.Material;
import org.springframework.data.domain.Pageable;
import zw.co.bamlo.erp.payload.request.MaterialRequest;

import java.util.Optional;

public interface MaterialService {

    Material createMaterial(Material material);

    Page<Material> getAllMaterials(Pageable pageable);

    Optional<Material> getMaterialById(Long id);

    Material updateMaterial(Long id, MaterialRequest materialRequest);

    void deleteMaterial(Long id);

    Optional<Material> findByCode(String code);

    Optional<Material> findByName(String name);
}