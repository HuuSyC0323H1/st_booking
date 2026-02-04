package com.nv.bookingservice.model.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"productPackages", "locations", "productType", "productPolicies"})
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_type_product")
    private Long productTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_type_product", referencedColumnName = "id", insertable = false, updatable = false)
    private ProductType productType;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<ProductPackage> productPackages = new ArrayList<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<ProductLocation> locations = new ArrayList<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<ProductPolicies> productPolicies = new ArrayList<>();

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 15, nullable = false, unique = true)
    private String code;

    @Column(name = "status", nullable = false)
    private Integer status;                                                     // Trạng thái của dịch vụ 0: lưu nháp, 1: chờ duyệt, 2: đã duyệt, 3: từ chối

    @Column(name = "time_day", nullable = false)
    private Integer timeDay;

    @Column(name = "time_night", nullable = false)
    private Integer timeNight;

    @Column(name = "short_description", length = 500, nullable = false)
    private String shortDescription;

    @Column(columnDefinition = "text", nullable = false)
    private String description;

    @Column(columnDefinition = "text", nullable = false)
    private String thumbnail;

    @Column(columnDefinition = "text")
    private String video;

    private BigDecimal rate;

    @Column(name = "comment_count")
    private Long commentCount;

    @Column(name = "booking_count")
    private Integer bookingCount;

    @Column(name = "view_count")
    private Integer viewCount;

    @Column(name = "count_1")
    private Long count1;

    @Column(name = "count_2")
    private Long count2;

    @Column(name = "count_3")
    private Long count3;

    @Column(name = "count_4")
    private Long count4;

    @Column(name = "count_5")
    private Long count5;

    @Column(name = "is_show", nullable = false)             //bật tắt dịch vụ
    private Boolean isShow;

    @Column(name = "is_trend")
    private Boolean isTrend;

    @Column(length = 100, nullable = false)
    private String supplier;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    public BigDecimal getRate() {
        return rate == null ? BigDecimal.TEN : rate;
    }
}
