package com.nv.bookingservice.model.product;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "program_price_per_day")
public class ProgramPricePerDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_product_package_program")
    private ProductPackageProgram productPackageProgram;

    // --- 2. Khung giờ nào? (Thay vì Long dayTimeId) ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_day_time", nullable = false)
    private DayTimeOfPackage dayTimeOfPackage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_object_price", nullable = false)
    private ObjectPrice objectPrice;
}
