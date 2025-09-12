package zw.co.bamlo.erp.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import zw.co.bamlo.erp.enums.Status;
import zw.co.bamlo.erp.handlers.BaseEntity;

import java.time.LocalDateTime;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "boqs")
public class BOQ extends BaseEntity {

    private String quotationNumber;

    private LocalDateTime quotationExpiry;

    private String reference;

    private String tinNumber;

    private String vendorNumber;

    @Enumerated(EnumType.STRING)
    private Status status;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;



}
