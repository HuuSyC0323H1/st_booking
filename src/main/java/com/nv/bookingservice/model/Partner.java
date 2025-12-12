package com.nv.bookingservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Tieppv
 * @date 8/8/2025 - 9:58 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
@Entity
@Table(name = "partners")
public class Partner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "type")
    private String type;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    @Column(name = "status")
    private Integer status;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "redirect_url")
    private String redirectUrl;

    @Column(name = "active_sync")
    private Integer activeSync;
}
