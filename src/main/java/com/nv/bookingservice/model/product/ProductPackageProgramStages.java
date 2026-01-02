package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"productPackageProgramConfigs","dayTimeOfPackages", "objectPrices"})
@Table(name = "product_package_program_stages")
public class ProductPackageProgramStages {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package", insertable = false, updatable = false)
    private Long productPackageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package", referencedColumnName = "id")
    private ProductPackage productPackage;

    @Column(name = "id_product_package_program", insertable = false, updatable = false)
    private Long productPackageProgramId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package_program", referencedColumnName = "id")
    private ProductPackageProgram productPackageProgram;

    @OneToMany(mappedBy = "productPackageProgramStage", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductPackageProgramConfig> productPackageProgramConfigs = new ArrayList<>();

    @OneToMany(mappedBy = "productPackageProgramStage", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DayTimeOfPackage> dayTimeOfPackages = new ArrayList<>();

    @OneToMany(mappedBy = "productPackageProgramStage", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ObjectPrice> objectPrices = new ArrayList<>();

    @Column(name = "status", nullable = false)
    private Integer status;          // 0: lưu nháp, 1: chờ duyệt, 2: đang chạy, 3: tạm dừng, 4: từ chối, 5: kết thúc

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}
