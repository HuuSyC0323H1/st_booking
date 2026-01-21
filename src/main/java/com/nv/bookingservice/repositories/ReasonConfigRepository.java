package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.ReasonConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReasonConfigRepository extends JpaRepository<ReasonConfig, Long> {

}
