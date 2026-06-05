package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.RefundRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

/**
 * @author Tieppv
 * @date 6/4/2026 - 4:28 PM
 * Description:
 */
public interface RefundRequestRepositoryCustom {
    Page<RefundRequest> search(
            String requestCode,
            String orderCode,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Integer status,
            Pageable pageable
    );
}
