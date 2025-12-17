package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"upPoints", "groupPackageSchedules", "productPackageObjects", "packageSurcharges", "packagePrograms"})
@Table(name = "product_package")
public class ProductPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product", referencedColumnName = "id", insertable = false, updatable = false)
    private Product product;

    @OneToMany( mappedBy = "productPackage", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true )
    private List<ProductPackageUpPoint> upPoints = new ArrayList<>();

    @OneToMany(mappedBy = "productPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductGroupPackageSchedule> groupPackageSchedules = new ArrayList<>();

    @OneToMany(mappedBy = "productPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductPackageObject> productPackageObjects = new ArrayList<>();

    @OneToMany(mappedBy = "productPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductPackageSurcharge> packageSurcharges = new ArrayList<>();

    @OneToMany(mappedBy = "productPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductPackageProgram> packagePrograms = new ArrayList<>();

    @Column(length = 20, nullable = false, unique = true)
    private String code;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(name = "ticket_booking_deadline", nullable = false)
    private Integer ticketBookingDeadline;

    @Column(length = 255, nullable = false)
    private String description;

    @Column(name = "regulations_customer", length = 255, nullable = false)
    private String regulationsCustomer;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "start")
    private LocalDate start;

    @Column(name = "end")
    private LocalDate end;
}