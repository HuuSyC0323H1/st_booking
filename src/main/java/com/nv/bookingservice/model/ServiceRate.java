package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.Data;

/**
 * @author Tieppv
 * @date 10/17/2025 - 9:19 AM
 * Description:
 */
@Data
public class ServiceRate {
    @Schema(description = "Mã loại vé")
    @Column(name = "service_rate_id")
    private String serviceRateId;

    @Schema(description = "Tên loại vé")
    @Column(name = "title")
    private String title;

    @Schema(description = "Loại đối tượng:\n" +
            "ADL - Người lớn\n" +
            "CHD - Trẻ em\n" +
            "SNR - Người cao tuổi")
    @Column(name = "classify")
    private String classify;

    @Schema(description = "Mô tả loại vé")
    @Column(name = "description")
    private String description;

    @Schema(description = "Mô tả ngắn loại vé")
    @Column(name = "description_short")
    private String descriptionShort;

    @Schema(description = "Mã nhà cung cấp")
    @Column(name = "supplier_id")
    private Integer supplierId;

    @Schema(description = "Mảng các thứ trong tuần. Viết tắt 3 chữ cái\n" +
            "đầu của thứ")
    @Column(name = "day_of_week")
    private String dayOfWeek;

    @Schema(description = "Ngày giờ bắt đầu. Định dạng là yyyy-MMdd HH:mm:ss")
    @Column(name = "start_date")
    private String startDate;

    @Schema(description = "Ngày giờ kết thúc. Định dạng là yyyyMM-dd HH:mm:ss")
    @Column(name = "end_date")
    private String endDate;

    @Schema(description = "Giá công bố")
    @Column(name = "default_price")
    private Double defaultPrice;
}
