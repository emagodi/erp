package zw.co.bamlo.erp.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import zw.co.bamlo.erp.handlers.BaseEntity;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "substructures")
public class Substructure extends BaseEntity {

   private double oneBrickWall;
   private double halfBrickWall;
   private double totalPerimeter;
   private double totalArea;
   private double veranda;
   private double projectDistance;
   private double topSoilExcavation;
   private double depth;
   private double width;
   private double excavation;
   private double cementFooting;
   private double cementSlab;
   private double termitePoison;
   private double riverSand;
   private double concrete;
   private double brickForce230;
   private double brickForce115;
   private double gravel;
   private double brickCourses;
   private double wallBricks230;
   private double wallBricks115;
   private double subTotalBricks;
   private double cementBrickwork;
   private double pitSand;
   private double subTotalCement;
   private double brickTonnagePerTrip;
   private double brickTrips;
   private double cementBagsPerLoad;
   private double cementTrips;
   private double brickTotalDistance;
   private double cementTotalDistance;
   private double totalTripDistance;

}
