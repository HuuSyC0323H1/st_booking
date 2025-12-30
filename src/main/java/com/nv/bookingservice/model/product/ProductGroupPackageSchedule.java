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
@ToString(exclude = {"productPackage", "infoSchedules"})
@Table(name = "product_group_package_schedule")
public class ProductGroupPackageSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package", insertable = false, updatable = false)
    private Long productPackageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package", referencedColumnName = "id")
    private ProductPackage productPackage;

    @OneToMany(mappedBy = "productGroupPackageSchedule", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductPackageInfoSchedule> infoSchedules = new ArrayList<>();

    @Column(nullable = false)
    private Integer stt;

    @Column(length = 50, nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}
