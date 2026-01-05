package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "product_package_program")
public class ProductPackageProgram {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package")
    private String productPackageId;

    @Column(name = "id_product")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product", referencedColumnName = "id", insertable = false, updatable = false)
    private Product product;

    @OneToMany(mappedBy = "productPackageProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductPackageProgramStages> productPackageProgramStageList = new ArrayList<>();

    @Column(name = "status", nullable = false)
    private Integer status;          // 0: lưu nháp, 1: chờ duyệt, 2: đang chạy, 3: tạm dừng, 4: từ chối, 5: kết thúc, 6: xóa

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "start_hour")
    private String startHour;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;


    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "code", nullable = false)
    private String code;
}
