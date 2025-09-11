package zw.co.bamlo.erp.payload.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialRequest {
    private String name;
    private String code;
    private String description;
    private String unit;
    private Double rate;
}
