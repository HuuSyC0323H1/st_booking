package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Document(indexName = "product_service")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductElk {

    @Id
    private Long id;                                            // Id của dịch vụ

    @Field(type = FieldType.Long, name = "product_type_id")
    @JsonProperty("product_type_id")
    private Long productTypeId;

    private String name;                                        // Tên của dịch vụ

    private String code;                                        // Mã của dịch vụ

    private Integer status;                                     // Trạng thái của dịch vụ

    private Boolean isHide;                                     //Bật tắt dịch vụ

    @Field(type = FieldType.Text, name = "short_description")
    @JsonProperty("short_description")
    private String shortDescription;                            // Mã tả ngắn của dịch vụ

    private String description;                                 // Mô tả của dịch vụ

    private List<Locations> locations;                          // Các địa điểm được gắn vào dịch vụ

    private String image;                                       // Ảnh của dịch vụ hoặc của địa điểm nhỏ

    @Field(type = FieldType.Scaled_Float, scalingFactor = 10)
    private BigDecimal rate;                                    // Điểm đánh giá của dich vụ hoặc địa điểm nhỏ

    @Field(type = FieldType.Long, name = "comment_count")
    @JsonProperty("comment_count")
    private Long commentCount;                                  // Số đánh giá của dịch vụ hoặc địa điểm nhỏ

    @Field(type = FieldType.Text, name = "start_date")
    @JsonProperty("start_date")
    private LocalDate startDate;

    @Field(type = FieldType.Text, name = "end_date")
    @JsonProperty("end_date")
    private LocalDate endDate;

    @Field(type = FieldType.Text, name = "start_hour")
    @JsonProperty("start_hour")
    private String startHour;

    @Field(type = FieldType.Integer, name = "time_day")
    @JsonProperty("time_day")
    private Integer timeDay;

    @Field(type = FieldType.Integer, name = "time_night")
    @JsonProperty("time_night")
    private Integer timeNight;

    @Field(type = FieldType.Scaled_Float, scalingFactor = 10, name = "list_price")
    @JsonProperty("list_price")
    private BigDecimal listPrice;                                     // Giá niêm yết của dịch vụ

    @Field(type = FieldType.Integer, name = "discount_percent")
    @JsonProperty("discount_percent")
    private Integer discountPercent;

    @Field(type = FieldType.Integer, name = "run")
    @JsonProperty
    private Integer run; // Trạng thái chạy dịch vụ: 0 - Chưa chạy, 1 - Đang chạy, 2 - Đã kết thúc   Rule: để 1 dịch vụ là đang chạy thì ít nhất 1 chương trình mở bán phải ở trạng thái đang chạy
}
