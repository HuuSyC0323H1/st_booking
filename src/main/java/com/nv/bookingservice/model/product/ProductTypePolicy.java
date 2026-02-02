package com.nv.bookingservice.model.product;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"productType"})
@Table(name = "product_type_policy")
public class ProductTypePolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_type", insertable = false, updatable = false)
    private Long productTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_type", referencedColumnName = "id")
    private ProductType productType;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(name = "code")
    private String code;

    @Column(name = "is_require", nullable = false)
    private Boolean isRequire;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "order")
    private Integer order;
}