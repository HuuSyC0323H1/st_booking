package com.nv.bookingservice.repositories.product;
import com.nv.bookingservice.infrastructure.constants.ApprovalTargetType;
import com.nv.bookingservice.model.product.ApprovalReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApprovalReasonRepository extends JpaRepository<ApprovalReason, Long> {
    Optional<ApprovalReason> findTopByTargetTypeAndTargetIdAndStatusOrderByCreatedAtDesc(
            ApprovalTargetType targetType,
            Long targetId,
            Integer status
    );
}

