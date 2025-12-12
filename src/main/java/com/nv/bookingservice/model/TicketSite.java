package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/16/2025 - 8:45 AM
 * Description: Bảng lưu trữ đồng bộ dữ liệu khu vui chơi
 */
@Getter
@Setter
@Entity
@Table(name = "ticket_sites")
public class TicketSite extends BaseEntity {

    @Schema(description = "Tên khu vui chơi")
    @Column(name = "name")
    private String name;

    @Schema(description = "Mã loại hình")
    @Column(name = "type_id")
    private Long typeId;

    @Schema(description = "Tên loại hình")
    @Column(name = "type_name")
    private String typeName;

    @Schema(description = "Chuỗi thương hiệu")
    @Column(name = "chain")
    private String chain;

    @Schema(description = "Tên quốc gia")
    @Column(name = "country")
    private String country;

    @Schema(description = "Tên tỉnh hoặc thành phố trực thuộc trung ương")
    @Column(name = "city")
    private String city;

    @Schema(description = "Tên quận/ huyện hoặc thành phố trực thuộc tỉnh")
    @Column(name = "district")
    private String district;

    @Schema(description = "Tên khu vực thuộc tỉnh/ thành phố")
    @Column(name = "area")
    private String area;

    @Schema(description = "Địa chỉ cụ thể")
    @Column(name = "address")
    private String address;

    @Schema(description = "Vị trí vĩ độ")
    @Column(name = "lat")
    private Double lat;

    @Schema(description = "Vị trí kinh độ")
    @Column(name = "lng")
    private Double lng;

    @Schema(description = "Mô tả khu vui chơi")
    @Column(name = "description")
    private String description;

    @Schema(description = "Chính sách thanh toán")
    @Column(name = "payment_policy")
    private String paymentPolicy;

    @Schema(description = "Chính sách huỷ")
    @Column(name = "cancellation_policy")
    private String cancellationPolicy;

    @Schema(description = "Chính sách khu vui chơi")
    @Column(name = "site_policy")
    private String sitePolicy;

    @Schema(description = "Thời gian mở cửa. Định dạng là HH:mm")
    @Column(name = "opening_time")
    private String openingTime;

    @Schema(description = "Thời gian đóng cửa. Định dạng là HH:mm")
    @Column(name = "closing_time")
    private String closingTime;

    @Schema(description = "Danh sách ảnh chính của khu vui chơi")
    @Column(name = "images")
    private String images;

    @Schema(description = "Danh sách ảnh nhỏ của khu vui chơi")
    @Column(name = "thumbs")
    private String thumbs;

    @Schema(description = "Số lượt đặt")
    @Column(name = "booking_count")
    private Long bookingCount;

    @Schema(description = "Avatar")
    @Column(name = "avatar")
    private String avatar;

    @Schema(description = "Có thể dùng")
    @Column(name = "available")
    private Boolean available;

    @Transient
    public List<String> getImageList() {
        return (images == null || images.isBlank())
                ? List.of()
                : Arrays.asList(images.split(","));
    }

    public void setImageList(List<String> list) {
        this.images = (list == null || list.isEmpty())
                ? null
                : String.join(",", list);
    }

    @Transient
    public List<String> getThumbList() {
        return (thumbs == null || thumbs.isBlank())
                ? List.of()
                : Arrays.asList(thumbs.split(","));
    }

    public void setThumbList(List<String> list) {
        this.thumbs = (list == null || list.isEmpty())
                ? null
                : String.join(",", list);
    }

}
