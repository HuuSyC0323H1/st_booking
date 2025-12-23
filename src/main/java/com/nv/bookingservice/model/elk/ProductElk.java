package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;

@Document(indexName = "product_service")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductElk {

    @Id
    private Long id;                                            // Id của dịch vụ

    private String name;                                        // Tên của dịch vụ

    private String locationId;                                  // Id của địa điểm

    private String image;                                       // Ảnh của dịch vụ hoặc của địa điểm nhỏ

    private String address;

    @Field(type = FieldType.Scaled_Float, scalingFactor = 10)
    private BigDecimal rate;                                    // Điểm đánh giá của dich vụ hoặc địa điểm nhỏ

    private Long commentCount;                                  // Số đánh giá của dịch vụ hoặc địa điểm nhỏ

    @Field(type = FieldType.Long, scalingFactor = 10)
    private Long listPrice;                                     // Giá niêm yết của dịch vụ

    private Integer discountPercent;
}
