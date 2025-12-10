package com.nv.bookingservice.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * @author Tieppv
 * @date 5/29/2025 - 3:14 PM
 * Description:
 */
@Table(name = "language_fields")
@Data
@Entity
public class LanguageField {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fromTable;

    private Long packageGroupId;

    private Long packageId;

    private String name;

    private String freeDataUnit;

    private String description;

    private String about;

    private String target;

    private String notes;

    private String langCode;

    private String packageGroupCode;

    private String packageGroupName;
}
