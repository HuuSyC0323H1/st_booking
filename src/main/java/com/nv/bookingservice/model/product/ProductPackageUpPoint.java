package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"productPackage"})
@Table(name = "product_package_up_point")
public class ProductPackageUpPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package", insertable = false, updatable = false)
    private Long productPackageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package", referencedColumnName = "id")
    private ProductPackage productPackage;

    private Integer city;
    private Integer ward;

    @Column(columnDefinition = "text", nullable = false)
    private String address;

    @Column(precision = 10, scale = 7, nullable = false)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7, nullable = false)
    private BigDecimal longitude;

    @Column(name = "check_in_time", nullable = false)
    private LocalTime checkInTime;

    @Column(name = "pickup_method", length = 500, nullable = false)
    private String pickupMethod;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}