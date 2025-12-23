package com.nv.bookingservice.model.product;

import jakarta.persistence.*;
import lombok.Data;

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
}
