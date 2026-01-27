package com.nv.bookingservice.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "mail_template")
public class MailTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String foundation;
    private Integer status;
    private String description;
    private String subject;
    private String icon;
    private String logo;
    private String title;
    private String contentHtml;
    private String item;
    private String sender;
    private String password;
    private String langCode;
    private String image;
    private String phone;
    private String mailSupport;
}
