package zw.co.bamlo.erp.payload.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubstructureResponse {

    private Long id;
    private double oneBrickWall;
    private double halfBrickWall;
    private double totalPerimeter;
    private double totalArea;
    private double veranda;
    private double topSoilExcavation;
    private double excavation;
    private double riverSand;
    private double pitSand;
    private double concrete;
    private double brickForce230;
    private double brickForce115;
    private double gravel;
    private double wallBricks230;
    private double wallBricks115;
    private double subTotalBricks;
    private double cementFooting;
    private double cementBrickwork;
    private double cementSlab;
    private double termitePoison;
    private double brickTrips;
    private double cementTrips;
    private double subTotalCement;
    private double brickTotalDistance;
    private double cementTotalDistance;
    private double totalTripDistance;
    private double projectDistance;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

}