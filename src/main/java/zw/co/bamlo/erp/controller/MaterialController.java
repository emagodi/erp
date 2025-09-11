package zw.co.bamlo.erp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zw.co.bamlo.erp.entities.Material;
import zw.co.bamlo.erp.exception.NotFoundException;
import zw.co.bamlo.erp.payload.request.MaterialRequest;
import zw.co.bamlo.erp.payload.response.MaterialResponse;
import zw.co.bamlo.erp.service.MaterialService;

import java.util.Optional;

@Tag(name = "Materials APIs", description = "APIs for managing materials")
@RestController
@RequestMapping("/api/v1/materials")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @PostMapping
    @Operation(summary = "Create Material",
            description = "Creates a new material with the provided details.")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER')")
    public ResponseEntity<MaterialResponse> createMaterial(@RequestBody MaterialRequest materialRequest) {
        Material material = Material.builder()
                .name(materialRequest.getName())
                .code(materialRequest.getCode())
                .description(materialRequest.getDescription())
                .unit(materialRequest.getUnit())
                .rate(materialRequest.getRate())
                .build();

        Material createdMaterial = materialService.createMaterial(material);
        MaterialResponse response = convertToResponse(createdMaterial);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get All Materials",
            description = "Retrieves a paginated list of all materials.")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER')")
    public ResponseEntity<Page<MaterialResponse>> getAllMaterials(@PageableDefault(size = 10) Pageable pageable) {
        Page<Material> materials = materialService.getAllMaterials(pageable);
        Page<MaterialResponse> response = materials.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Material by ID",
            description = "Retrieves a material by its ID.")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER')")
    public ResponseEntity<MaterialResponse> getMaterialById(@PathVariable Long id) {
        Optional<Material> materialOptional = materialService.getMaterialById(id);
        return materialOptional.map(material -> ResponseEntity.ok(convertToResponse(material)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Material",
            description = "Updates the details of an existing material by its ID.")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER')")
    public ResponseEntity<MaterialResponse> updateMaterial(@PathVariable Long id, @RequestBody MaterialRequest materialRequest) {
        Material updatedMaterial = materialService.updateMaterial(id, materialRequest);
        MaterialResponse response = convertToResponse(updatedMaterial);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Material",
            description = "Deletes a material by its ID.")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER')")
    public ResponseEntity<String> deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.ok("Material with ID " + id + " has been deleted.");
    }


    @GetMapping("/code/{code}")
    @Operation(summary = "Get Material by Code",
            description = "Retrieves a material by its unique code.")
    public ResponseEntity<MaterialResponse> getMaterialByCode(@PathVariable String code) {
        Material material = materialService.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Material with code " + code + " not found"));
        MaterialResponse response = convertToResponse(material);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "Get Material by Name",
            description = "Retrieves a material by its name.")
    public ResponseEntity<MaterialResponse> getMaterialByName(@PathVariable String name) {
        Material material = materialService.findByName(name)
                .orElseThrow(() -> new NotFoundException("Material with name " + name + " not found"));
        MaterialResponse response = convertToResponse(material);
        return ResponseEntity.ok(response);
    }

    private MaterialResponse convertToResponse(Material material) {
        return MaterialResponse.builder()
                .id(material.getId())
                .name(material.getName())
                .code(material.getCode())
                .description(material.getDescription())
                .unit(material.getUnit())
                .rate(material.getRate())
                .createdAt(material.getCreatedAt())
                .createdBy(material.getCreatedBy())
                .updatedAt(material.getUpdatedAt())
                .updatedBy(material.getUpdatedBy())
                .build();
    }
}
