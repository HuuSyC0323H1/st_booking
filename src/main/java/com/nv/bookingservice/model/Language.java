package com.nv.bookingservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "languages")
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Schema(description = "Mã ngôn ngữ")
    @Column(name = "lang_code")
    private String langCode;

    @Schema(description = "Tên ngôn ngữ")
    @Column(name = "name")
    private String name;

    @Schema(description = "Link ảnh")
    @Column(name = "logo")
    private String logo;

    @Schema(description = "Trạng thái")
    @Column(name = "status")
    private Integer status;
}
