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
@ToString(exclude = {"productPackageProgram", "objectEntity"})
@Table(name = "object_price")
public class ObjectPrice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package_program", insertable = false, updatable = false)
    private Long productPackageProgramId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package_program", referencedColumnName = "id")
    private ProductPackageProgram productPackageProgram;

    @Column(name = "id_object")
    private Long objectId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_object", referencedColumnName = "id", insertable = false, updatable = false)
    private ObjectEntity objectEntity;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = "platform_fee", precision = 15, scale = 2)
    private BigDecimal platformFee;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer unit;                              // 0: theo số tiền     1: theo phân trăm

    @Column(name = "pricing_method", nullable = false)
    private Integer pricingMethod;                     // 0: giảm | chia     1: cộng | nhân

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}
