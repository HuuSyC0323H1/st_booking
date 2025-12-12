package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author Tieppv
 * @date 10/16/2025 - 4:11 PM
 * Description:
 */
@Getter
@Setter
@Entity
@Table(name = "partner_mappings")
public class PartnerMapping extends BaseEntity {

    @Schema(description = "id đối tác")
    @Column(name = "partner_id")
    private Long partnerId;

    @Schema(description = "Loại dữ liệu (booking, ticket,.....)")
    @Column(name = "local_entity_type")
    private String localEntityType;

    @Schema(description = "ID nội bộ")
    @Column(name = "local_entity_id")
    private Long localEntityId;

    @Schema(description = "ID đối tác")
    @Column(name = "partner_entity_id")
    private Long partnerEntityId;

    @Schema(description = "Trạng thái đồng bộ")
    @Column(name = "sync_status")
    private Integer syncStatus;

    @Schema(description = "Lần đồng bộ cuối cùng")
    @Column(name = "last_sync_at")
    private Date lastSyncAt;
}
