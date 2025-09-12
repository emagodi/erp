package zw.co.bamlo.erp.payload.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubstructureRequest {

    private double oneBrickWall;
    private double halfBrickWall;
    private double totalArea;
    private double veranda;
    private double projectDistance;
    private double depth;
    private double width;
    private double brickCourses;
    private double brickTonnagePerTrip;
    private double cementBagsPerLoad;
}
