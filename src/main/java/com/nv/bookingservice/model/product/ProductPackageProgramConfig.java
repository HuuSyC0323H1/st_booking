package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class ProductPackageProgramConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package_program_stage", insertable = false, updatable = false)
    private Long productPackageProgramStageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package_program_stage", referencedColumnName = "id")
    private ProductPackageProgramStages productPackageProgramStage;

    private String configName;

    private Integer type;

    private String name;  //ignoreWeekend: Trừ tất cả ngày cuối tuần ( T7&CN),          ignoreHolliday: Trừ tất cả ngày lễ,         ignoreTimeRange: Trừ khoảng thời gian tự chọn,          ignoreOption: Trừ ngày tự chọn

    private String date;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}
