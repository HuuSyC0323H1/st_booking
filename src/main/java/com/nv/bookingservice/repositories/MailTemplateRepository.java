package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.MailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailTemplateRepository extends JpaRepository<MailTemplate, Long> {
    MailTemplate findByCode(String code);
}
