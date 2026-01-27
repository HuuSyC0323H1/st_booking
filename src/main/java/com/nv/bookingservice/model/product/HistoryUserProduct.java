package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "history_user_product")
public class HistoryUserProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id")
    private Long userId;
    @Column(name = "id_product")
    private Long productId;
    @Column(name = "is_search")
    private Integer isSearch;
    @Column(name = "key_search")
    private String keySearch;
    @Column(name = "created")
    private LocalDateTime created;
}
