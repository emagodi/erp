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
@Table(name = "materials")
public class Material extends BaseEntity {

    private String name;
    private String code;
    private String description;
    private String unit;
    private Double rate;
}
