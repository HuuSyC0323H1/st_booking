package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "day_time_of_package")
public class DayTimeOfPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package_program_stage", insertable = false, updatable = false)
    private Long productPackageProgramStageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package_program_stage", referencedColumnName = "id")
    private ProductPackageProgramStages productPackageProgramStage;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    private String hour;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}
