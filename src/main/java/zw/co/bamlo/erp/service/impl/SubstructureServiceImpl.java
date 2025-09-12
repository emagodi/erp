package zw.co.bamlo.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.co.bamlo.erp.entities.Substructure;
import zw.co.bamlo.erp.exception.NotFoundException;
import zw.co.bamlo.erp.payload.request.SubstructureRequest;
import zw.co.bamlo.erp.payload.response.SubstructureResponse;
import zw.co.bamlo.erp.repository.SubstructureRepository;
import zw.co.bamlo.erp.service.SubstructureService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SubstructureServiceImpl implements SubstructureService {

    private final SubstructureRepository substructureRepository;

    @Override
    public SubstructureResponse createSubstructure(SubstructureRequest request) {

        // Retrieve the currently authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = null;

        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                currentUsername = ((UserDetails) principal).getUsername();
            } else {
                currentUsername = principal.toString(); // Fallback for other authentication methods
            }
        }

        // Create a new Substructure entity and calculate the other fields
        Substructure substructure = new Substructure();
        substructure.setOneBrickWall(request.getOneBrickWall());
        substructure.setHalfBrickWall(request.getHalfBrickWall());
        substructure.setTotalArea(request.getTotalArea());
        substructure.setVeranda(request.getVeranda());
        substructure.setProjectDistance(request.getProjectDistance());
        substructure.setDepth(request.getDepth());
        substructure.setWidth(request.getWidth());
        substructure.setBrickCourses(request.getBrickCourses());
        substructure.setBrickTonnagePerTrip(request.getBrickTonnagePerTrip());
        substructure.setCementBagsPerLoad(request.getCementBagsPerLoad());


        // Perform calculations for other fields
        double totalPerimeter = calculateTotalPerimeter(request);
        double topSoilExcavation = calculateTopSoilExcavation(request);
        double excavation = calculateExcavation(totalPerimeter, request.getDepth(), request.getWidth());
        double cementFooting = calculateCementFooting(totalPerimeter);
        double cementSlab = calculateCementSlab(request);
        double termitePoison = calculateTermitePoison(request);
        double riverSand = calculateRiverSand(cementFooting, cementSlab);
        double concrete = calculateConcrete(cementFooting, cementSlab);
        double brickForce230 = calculateBrickForce230(request.getOneBrickWall());
        double brickForce115 = calculateBrickForce115(request.getHalfBrickWall());
        double gravel = calculateGravel(totalPerimeter);
        double wallBricks230 = calculateWallBricks230(request.getOneBrickWall(), request.getBrickCourses());
        double wallBricks115 = calculateWallBricks115(request.getHalfBrickWall(), request.getBrickCourses());
        double subTotalBricks = calculateSubTotalBricks(wallBricks230, wallBricks115);
        double cementBrickwork = calculateCementBrickwork(subTotalBricks);
        double pitSand = calculatePitSand(cementBrickwork);
        double subTotalCement = calculateSubTotalCement(cementFooting, cementSlab, cementBrickwork);
        double brickTrips = calculateBrickTrips(subTotalBricks, request.getBrickTonnagePerTrip());
        double cementTrips = calculateCementTrips(subTotalCement, request.getCementBagsPerLoad());
        double brickTotalDistance = calculateBrickTotalDistance(brickTrips, request.getProjectDistance());
        double cementTotalDistance = calculateCementTotalDistance(cementTrips, request.getProjectDistance());
        double totalTripDistance = calculateTotalTripDistance(brickTotalDistance, cementTotalDistance);

        // Set calculated values
        substructure.setTotalPerimeter(totalPerimeter);
        substructure.setTopSoilExcavation(topSoilExcavation);
        substructure.setExcavation(excavation);
        substructure.setCementFooting(cementFooting);
        substructure.setCementSlab(cementSlab);
        substructure.setTermitePoison(termitePoison);
        substructure.setRiverSand(riverSand);
        substructure.setConcrete(concrete);
        substructure.setBrickForce230(brickForce230);
        substructure.setBrickForce115(brickForce115);
        substructure.setGravel(gravel);
        substructure.setWallBricks230(wallBricks230);
        substructure.setWallBricks115(wallBricks115);
        substructure.setSubTotalBricks(subTotalBricks);
        substructure.setCementBrickwork(cementBrickwork);
        substructure.setPitSand(pitSand);
        substructure.setSubTotalCement(subTotalCement);
        substructure.setBrickTrips(brickTrips);
        substructure.setCementTrips(cementTrips);
        substructure.setBrickTotalDistance(brickTotalDistance);
        substructure.setCementTotalDistance(cementTotalDistance);
        substructure.setTotalTripDistance(totalTripDistance);
        // Add more calculations as needed

        // Set createdBy and updatedBy fields
        substructure.setCreatedBy(currentUsername);
        substructure.setUpdatedBy(currentUsername);
        substructure.setUpdatedAt(LocalDateTime.now());


        // Save the substructure to the database
        Substructure savedSubstructure = substructureRepository.save(substructure);

        // Return the response DTO
        return mapToResponse(savedSubstructure);
    }

    @Override
    public SubstructureResponse updateSubstructure(Long id, SubstructureRequest request) {
        // Retrieve the existing substructure from the database
        Substructure existingSubstructure = substructureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Substructure not found"));

        // Update fields only if they are provided in the request
        if (request.getOneBrickWall() != 0) {
            existingSubstructure.setOneBrickWall(request.getOneBrickWall());
        }
        if (request.getHalfBrickWall() != 0) {
            existingSubstructure.setHalfBrickWall(request.getHalfBrickWall());
        }
        if (request.getTotalArea() != 0) {
            existingSubstructure.setTotalArea(request.getTotalArea());
        }
        if (request.getVeranda() != 0) {
            existingSubstructure.setVeranda(request.getVeranda());
        }
        if (request.getProjectDistance() != 0) {
            existingSubstructure.setProjectDistance(request.getProjectDistance());
        }
        if (request.getDepth() != 0) {
            existingSubstructure.setDepth(request.getDepth());
        }
        if (request.getWidth() != 0) {
            existingSubstructure.setWidth(request.getWidth());
        }
        if (request.getBrickCourses() != 0) {
            existingSubstructure.setBrickCourses(request.getBrickCourses());
        }
        if (request.getBrickTonnagePerTrip() != 0) {
            existingSubstructure.setBrickTonnagePerTrip(request.getBrickTonnagePerTrip());
        }
        if (request.getCementBagsPerLoad() != 0) {
            existingSubstructure.setCementBagsPerLoad(request.getCementBagsPerLoad());
        }

        // Prepare a temporary SubstructureRequest for calculations
        SubstructureRequest calculationRequest = new SubstructureRequest();
        calculationRequest.setOneBrickWall(existingSubstructure.getOneBrickWall());
        calculationRequest.setHalfBrickWall(existingSubstructure.getHalfBrickWall());
        calculationRequest.setTotalArea(existingSubstructure.getTotalArea());

        // Update the temporary request with new values if provided
        if (request.getOneBrickWall() != 0) {
            calculationRequest.setOneBrickWall(request.getOneBrickWall());
        }
        if (request.getHalfBrickWall() != 0) {
            calculationRequest.setHalfBrickWall(request.getHalfBrickWall());
        }
        if (request.getTotalArea() != 0) {
            calculationRequest.setTotalArea(request.getTotalArea());
        }

        // Calculate total perimeter using the updated or existing values
        double totalPerimeter = calculateTotalPerimeter(calculationRequest);
        existingSubstructure.setTotalPerimeter(totalPerimeter);

        // Calculate dependent values using the temporary request
        double topSoilExcavation = calculateTopSoilExcavation(calculationRequest);
        existingSubstructure.setTopSoilExcavation(topSoilExcavation);

        double cementSlab = calculateCementSlab(calculationRequest);
        existingSubstructure.setCementSlab(cementSlab);

        double termitePoison = calculateTermitePoison(calculationRequest);
        existingSubstructure.setTermitePoison(termitePoison);

        // Continue with other calculations
        double excavation = calculateExcavation(totalPerimeter, existingSubstructure.getDepth(), existingSubstructure.getWidth());
        existingSubstructure.setExcavation(excavation);

        double cementFooting = calculateCementFooting(totalPerimeter);
        existingSubstructure.setCementFooting(cementFooting);

        double riverSand = calculateRiverSand(cementFooting, cementSlab);
        existingSubstructure.setRiverSand(riverSand);

        double concrete = calculateConcrete(cementFooting, cementSlab);
        existingSubstructure.setConcrete(concrete);

        double brickForce230 = calculateBrickForce230(existingSubstructure.getOneBrickWall());
        existingSubstructure.setBrickForce230(brickForce230);

        double brickForce115 = calculateBrickForce115(existingSubstructure.getHalfBrickWall());
        existingSubstructure.setBrickForce115(brickForce115);

        double gravel = calculateGravel(totalPerimeter);
        existingSubstructure.setGravel(gravel);

        double wallBricks230 = calculateWallBricks230(existingSubstructure.getOneBrickWall(), existingSubstructure.getBrickCourses());
        existingSubstructure.setWallBricks230(wallBricks230);

        double wallBricks115 = calculateWallBricks115(existingSubstructure.getHalfBrickWall(), existingSubstructure.getBrickCourses());
        existingSubstructure.setWallBricks115(wallBricks115);

        double subTotalBricks = calculateSubTotalBricks(wallBricks230, wallBricks115);
        existingSubstructure.setSubTotalBricks(subTotalBricks);

        double cementBrickwork = calculateCementBrickwork(subTotalBricks);
        existingSubstructure.setCementBrickwork(cementBrickwork);

        double pitSand = calculatePitSand(cementBrickwork);
        existingSubstructure.setPitSand(pitSand);

        double subTotalCement = calculateSubTotalCement(cementFooting, cementSlab, cementBrickwork);
        existingSubstructure.setSubTotalCement(subTotalCement);

        double brickTrips = calculateBrickTrips(subTotalBricks, existingSubstructure.getBrickTonnagePerTrip());
        existingSubstructure.setBrickTrips(brickTrips);

        double cementTrips = calculateCementTrips(subTotalCement, existingSubstructure.getCementBagsPerLoad());
        existingSubstructure.setCementTrips(cementTrips);

        double brickTotalDistance = calculateBrickTotalDistance(brickTrips, existingSubstructure.getProjectDistance());
        existingSubstructure.setBrickTotalDistance(brickTotalDistance);

        double cementTotalDistance = calculateCementTotalDistance(cementTrips, existingSubstructure.getProjectDistance());
        existingSubstructure.setCementTotalDistance(cementTotalDistance);

        double totalTripDistance = calculateTotalTripDistance(brickTotalDistance, cementTotalDistance);
        existingSubstructure.setTotalTripDistance(totalTripDistance);

        // Save the updated substructure to the database
        Substructure updatedSubstructure = substructureRepository.save(existingSubstructure);

        // Return the response DTO
        return mapToResponse(updatedSubstructure);
    }


    @Override
    public SubstructureResponse getSubstructureById(Long id) {
        Substructure substructure = substructureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Substructure with id " + id + " not found"));
        return mapToResponse(substructure);
    }


    @Override
    public void deleteSubstructureById(Long id) {
        Substructure substructure = substructureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Substructure with id " + id + " not found"));
        substructureRepository.delete(substructure);
    }

    private double calculateTotalPerimeter(SubstructureRequest request) {
        return request.getOneBrickWall() + request.getHalfBrickWall();
    }

    private double calculateTopSoilExcavation(SubstructureRequest request) {
        return request.getTotalArea() * 0.4;
    }

    private double calculateExcavation(double totalPerimeter, double depth, double width) {
        return totalPerimeter * depth * width;
    }

    private double calculateCementFooting(double totalPerimeter) {
        return totalPerimeter * 0.23 * 0.7 * 3;
    }

    private double calculateCementSlab(SubstructureRequest request) {
        return request.getTotalArea() * 0.1 * 3;
    }

    private double calculateTermitePoison(SubstructureRequest request) {
        return request.getTotalArea() / 10;
    }

    private double calculateRiverSand(double cementFooting, double cementSlab) {
        return cementFooting + cementSlab;
    }

    private double calculateConcrete(double cementFooting, double cementSlab) {
        return cementFooting + cementSlab;
    }

    private double calculateBrickForce230(double oneBrickWall) {
        return (oneBrickWall / 15) * 3;
    }

    private double calculateBrickForce115(double halfBrickWall) {
        return (halfBrickWall / 15) * 3;
    }

    private double calculateGravel(double totalPerimeter) {
        return totalPerimeter * 0.5;
    }

    private double calculateWallBricks230(double oneBrickWall, double brickCourses) {
        return (oneBrickWall / 0.23) * 2 * brickCourses;
    }

    private double calculateWallBricks115(double halfBrickWall, double brickCourses) {
        return (halfBrickWall / 0.23) * brickCourses;
    }

    private double calculateSubTotalBricks(double wallBricks230, double wallBricks115) {
        return wallBricks230 + wallBricks115;
    }

    private double calculateCementBrickwork(double subTotalBricks) {
        return subTotalBricks / 250;
    }

    private double calculatePitSand(double cementBrickwork) {
        return cementBrickwork * 3;
    }

    private double calculateSubTotalCement(double cementFooting, double cementSlab, double cementBrickwork) {
        return cementFooting + cementSlab + cementBrickwork;
    }

    private double calculateBrickTrips(double subTotalBricks, double brickTonnagePerTrip) {
        return subTotalBricks / brickTonnagePerTrip;
    }

    private double calculateCementTrips(double subTotalCement, double cementBagsPerLoad) {
        return subTotalCement / cementBagsPerLoad;
    }

    private double calculateBrickTotalDistance(double brickTrips3000, double projectDistance) {
        return brickTrips3000 * projectDistance;
    }

    private double calculateCementTotalDistance(double cementTrips, double projectDistance) {
        return cementTrips * projectDistance;
    }

    private double calculateTotalTripDistance(double brickTotalDistance, double cementTotalDistance) {
        return brickTotalDistance + cementTotalDistance;
    }

    private SubstructureResponse mapToResponse(Substructure substructure) {
        return SubstructureResponse.builder()
                .id(substructure.getId())
                .oneBrickWall(substructure.getOneBrickWall())
                .halfBrickWall(substructure.getHalfBrickWall())
                .totalPerimeter(substructure.getTotalPerimeter())
                .totalArea(substructure.getTotalArea())
                .veranda(substructure.getVeranda())
                .projectDistance(substructure.getProjectDistance())
                .topSoilExcavation(substructure.getTopSoilExcavation())
                .excavation(substructure.getExcavation())
                .riverSand(substructure.getRiverSand())
                .pitSand(substructure.getPitSand())
                .concrete(substructure.getConcrete())
                .brickForce230(substructure.getBrickForce230())
                .brickForce115(substructure.getBrickForce115())
                .gravel(substructure.getGravel())
                .wallBricks230(substructure.getWallBricks230())
                .wallBricks115(substructure.getWallBricks115())
                .subTotalBricks(substructure.getSubTotalBricks())
                .cementFooting(substructure.getCementFooting())
                .cementBrickwork(substructure.getCementBrickwork())
                .cementSlab(substructure.getCementSlab())
                .termitePoison(substructure.getTermitePoison())
                .brickTrips(substructure.getBrickTrips())
                .cementTrips(substructure.getCementTrips())
                .subTotalCement(substructure.getSubTotalCement())
                .brickTotalDistance(substructure.getBrickTotalDistance())
                .cementTotalDistance(substructure.getCementTotalDistance())
                .totalTripDistance(substructure.getTotalTripDistance())
                .createdBy(substructure.getCreatedBy())
                .updatedAt(substructure.getUpdatedAt())
                .updatedBy(substructure.getUpdatedBy())
                .build();
    }

}
