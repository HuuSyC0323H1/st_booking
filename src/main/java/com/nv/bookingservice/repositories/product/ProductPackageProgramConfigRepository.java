package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageProgramConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductPackageProgramConfigRepository extends JpaRepository<ProductPackageProgramConfig, Long> {


}
