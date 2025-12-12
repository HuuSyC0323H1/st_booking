package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tieppv
 * @date 10/16/2025 - 3:57 PM
 * Description:
 */
@Getter
@Setter
@Entity
@Table(name = "ticket_site_types")
public class TicketSiteType extends BaseEntity {
    @Schema(description = "Tên loại hình")
    @Column(name = "name")
    private String name;
}
