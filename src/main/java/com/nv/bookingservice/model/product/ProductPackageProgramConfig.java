package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Data
public class ProductPackageProgramConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_package_program", insertable = false, updatable = false)
    private Long productPackageProgramId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package_program", referencedColumnName = "id")
    private ProductPackageProgram productPackageProgram;

    private String name;

    private String date;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}
