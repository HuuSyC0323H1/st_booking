package com.nv.bookingservice.model.product;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"productGroupPackageSchedule"})
@Table(name = "product_package_info_schedule")
public class ProductPackageInfoSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_group_package_schedule", insertable = false, updatable = false)
    private Long productGroupPackageScheduleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_group_package_schedule", referencedColumnName = "id")
    private ProductGroupPackageSchedule productGroupPackageSchedule;

    @Column(name = "hours")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime hours;

    @Column(name = "id_address", length = 50, nullable = true)
    private String idAddress;

    @Column(length = 254, nullable = false)
    private String address;

    @Column(length = 1000, nullable = false)
    private String description;

    @Column(name = "url_images", columnDefinition = "text")
    private String urlImages;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}
