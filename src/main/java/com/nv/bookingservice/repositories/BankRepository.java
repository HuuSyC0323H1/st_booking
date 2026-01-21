package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Bank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankRepository extends JpaRepository<Bank, Long> {
    Bank findByMappingValue(Long mappingValue);

    Page<Bank> findByCode(String keyword, Pageable pageable);
}
