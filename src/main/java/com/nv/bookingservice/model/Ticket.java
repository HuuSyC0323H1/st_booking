package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tieppv
 * @date 10/16/2025 - 5:08 PM
 * Description:
 */
@Getter
@Setter
@Entity
@Table(name = "tickets")
public class Ticket extends BaseEntity {

    @Schema(description = "Mã nhóm loại vé")
    @Column(name = "service_group_id")
    private String serviceGroupId;

    @Schema(description = "Tên nhóm loại vé")
    @Column(name = "title")
    private String title;

    @Schema(description = "Mô tả nhóm loại vé")
    @Column(name = "description")
    private String description;

    @Schema(description = "Mô tả ngắn nhóm loại vé")
    @Column(name = "description_short")
    private String descriptionShort;
}
