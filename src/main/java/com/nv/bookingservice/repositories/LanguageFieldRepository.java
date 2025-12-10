package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.LanguageField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author Tieppv
 * @date 5/29/2025 - 3:15 PM
 * Description:
 */
@Repository
public interface LanguageFieldRepository extends JpaRepository<LanguageField, Long> {
    @Query(value = " SELECT * FROM language_fields lf " +
            " WHERE (lf.package_group_id = ?1 OR ?1 IS NULL OR ?1 LIKE '') " +
            " AND (lf.lang_code = ?2 OR ?2 IS NULL OR ?2 LIKE '') LIMIT 1",
            nativeQuery = true)
    LanguageField getPackageGroupLanguage(Long packageGroupId, String langCode);
}
