package zw.co.bamlo.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.co.bamlo.erp.entities.Material;
import zw.co.bamlo.erp.exception.NotFoundException;
import zw.co.bamlo.erp.payload.request.MaterialRequest;
import zw.co.bamlo.erp.repository.MaterialRepository;
import zw.co.bamlo.erp.service.MaterialService;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MaterialServiceImpl implements MaterialService {


    private final MaterialRepository materialRepository;

    @Override
    public Material createMaterial(Material material) {
        material.setCreatedAt(LocalDateTime.now());
        return materialRepository.save(material);
    }

    @Override
    public Page<Material> getAllMaterials(Pageable pageable) {
        return materialRepository.findAll(pageable);
    }

    @Override
    public Optional<Material> getMaterialById(Long id) {
        return Optional.ofNullable(materialRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Material with ID " + id + " not found")));
    }

    @Override
    public Material updateMaterial(Long id, MaterialRequest materialRequest) {
        Material existingMaterial = materialRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Material with ID " + id + " not found"));

        if (materialRequest.getName() != null) {
            existingMaterial.setName(materialRequest.getName());
        }
        if (materialRequest.getCode() != null) {
            existingMaterial.setCode(materialRequest.getCode());
        }
        if (materialRequest.getDescription() != null) {
            existingMaterial.setDescription(materialRequest.getDescription());
        }
        if (materialRequest.getUnit() != null) {
            existingMaterial.setUnit(materialRequest.getUnit());
        }
        if (materialRequest.getRate() != null) {
            existingMaterial.setRate(materialRequest.getRate());
        }
        existingMaterial.setUpdatedAt(LocalDateTime.now());
        return materialRepository.save(existingMaterial);
    }

    @Override
    public void deleteMaterial(Long id) {
        if (!materialRepository.existsById(id)) {
            throw new NotFoundException("Material with ID " + id + " not found");
        }
        materialRepository.deleteById(id);
    }

    @Override
    public Optional<Material> findByCode(String code) {
        return Optional.ofNullable(materialRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Material with code " + code + " not found")));
    }

    @Override
    public Optional<Material> findByName(String name) {
        return Optional.ofNullable(materialRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Material with name " + name + " not found")));
    }
}
