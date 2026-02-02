package com.nv.bookingservice.model.product;

import com.nv.bookingservice.infrastructure.constants.CancelUnit;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"product", "productTypePolicy"})
@Table(name = "product_policies")
public class ProductPolicies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_product_type_policy")
    private Long productTypePolicyId;

    @Column(name = "id_product")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_type_policy", referencedColumnName = "id", insertable = false, updatable = false)
    private ProductTypePolicy productTypePolicy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product", referencedColumnName = "id", insertable = false, updatable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancel_unit")
    private CancelUnit cancelUnit;

    @Column(name = "cancel_duration")
    private Integer cancelDuration;

    @Column(columnDefinition = "text", nullable = false)
    private String value;

    @Column(name = "cancel_unit")
    private String cancelUnit;

    @Column(name = "cancel_duration")
    private Integer cancelDuration;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;
}