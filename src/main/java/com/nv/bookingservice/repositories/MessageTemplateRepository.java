package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.MessageTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MessageTemplateRepository extends JpaRepository<MessageTemplate, Long> {

    @Query(value = "Select ms.message from MessageTemplate ms where " +
            "ms.code = :code ")
    String messageCode(String code);

    Optional<MessageTemplate> findByCodeAndLanguageCode(String code, String languageCode);
}