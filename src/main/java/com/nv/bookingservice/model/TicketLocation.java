package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tieppv
 * @date 10/16/2025 - 3:52 PM
 * Description:
 */
@Getter
@Setter
@Entity
@Table(name = "ticket_locations")
public class TicketLocation extends BaseEntity {

    @Schema(description = "Loại vị trí:\n" +
            "2 - Đất nước\n" +
            "1 - Tỉnh/Thành phố thuộc trung ương\n" +
            "0 - Quận/Huyện/Thành phố thuộc tỉnh\n" +
            "-1 - Khu vực thuộc Tỉnh/Thành phố thuộc trung ương")
    @Column(name = "type")
    private Integer type;

    @Schema(description = "Mã vị trí mà vị trí hiện tại trực thuộc")
    @Column(name = "parent")
    private Integer parent;

    @Schema(description = "Tên vị trí")
    @Column(name = "name")
    private String name;

}
