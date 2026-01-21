package com.nv.bookingservice.model.product;

import com.nv.bookingservice.infrastructure.constants.ApprovalTargetType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "approval_reason")
@Data
public class ApprovalReason {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type")
    private ApprovalTargetType targetType;

    @Column(name = "target_id")
    private Long targetId;

    private Integer status;

    private String reason;

    private LocalDateTime createdAt;

    private String createdBy;
}

