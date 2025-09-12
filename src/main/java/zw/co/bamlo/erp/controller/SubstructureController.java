package zw.co.bamlo.erp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zw.co.bamlo.erp.payload.request.SubstructureRequest;
import zw.co.bamlo.erp.payload.response.SubstructureResponse;
import zw.co.bamlo.erp.service.SubstructureService;

@Tag(name = "Substructure", description = "Endpoints for managing substructures")
@RestController
@RequestMapping("/api/v1/substructures")
@RequiredArgsConstructor
public class SubstructureController {

    private final SubstructureService substructureService;

    @PostMapping("/create")
    @Operation(summary = "Create a new substructure", description = "Creates a new substructure with the provided details")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER', 'QS', 'SENIORQS')")
    public ResponseEntity<SubstructureResponse> createSubstructure(@RequestBody SubstructureRequest request) {
        SubstructureResponse response = substructureService.createSubstructure(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update an existing substructure", description = "Updates the substructure with the specified ID")
    @PreAuthorize("hasAuthority('WRITE_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER', 'QS', 'SENIORQS')")
    public ResponseEntity<SubstructureResponse> updateSubstructure(
            @PathVariable Long id,
            @RequestBody SubstructureRequest request) {
        SubstructureResponse response = substructureService.updateSubstructure(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/findBy/{id}")
    @Operation(summary = "Get substructure by ID", description = "Retrieves the substructure with the specified ID")
    @PreAuthorize("hasAuthority('READ_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER', 'QS', 'SENIORQS')" )
    public ResponseEntity<SubstructureResponse> getSubstructureById(@PathVariable Long id) {
        SubstructureResponse response = substructureService.getSubstructureById(id);
        return ResponseEntity.ok(response);
    }

    // delete substructure by id
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Delete substructure by ID", description = "Deletes the substructure with the specified ID")
    @PreAuthorize("hasAuthority('READ_PRIVILEGE') and hasAnyRole('MANAGINGDIRECTOR', 'ADMIN', 'PM', 'USER', 'QS', 'SENIORQS')" )
    public ResponseEntity<Void> deleteSubstructureById(@PathVariable Long id) {
        substructureService.deleteSubstructureById(id);
        return ResponseEntity.noContent().build();
    }
}
