package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Bank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankRepository extends JpaRepository<Bank, Long> {
    Bank findByMappingValue(Long mappingValue);
}
