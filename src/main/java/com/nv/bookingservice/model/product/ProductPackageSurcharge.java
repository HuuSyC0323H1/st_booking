package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "product_package_surcharge")
public class ProductPackageSurcharge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package", insertable = false, updatable = false)
    private Long productPackageId;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package", referencedColumnName = "id")
    private ProductPackage productPackage;

    @Column(name = "id_surcharge")
    private Long surchargeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_surcharge", referencedColumnName = "id", insertable = false, updatable = false)
    private Surcharge surcharge;

    @Column(precision = 15, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}
