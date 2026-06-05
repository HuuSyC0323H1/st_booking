package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.RefundRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @author Tieppv
 * @date 6/4/2026 - 4:29 PM
 * Description:
 */
@Repository
@RequiredArgsConstructor
public class RefundRequestRepositoryCustomImpl implements RefundRequestRepositoryCustom {
    private final MongoTemplate mongoTemplate;

    @Override
    public Page<RefundRequest> search(String requestCode, String orderCode, LocalDateTime startDate, LocalDateTime endDate, Integer status, Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();

        if (StringUtils.hasText(requestCode)) {
            criteriaList.add(
                    Criteria.where("request_code")
                            .regex(Pattern.quote(requestCode), "i")
            );
        }

        if (StringUtils.hasText(orderCode)) {
            criteriaList.add(
                    Criteria.where("order_code")
                            .regex(Pattern.quote(orderCode), "i")
            );
        }

        if (status != null) {
            criteriaList.add(
                    Criteria.where("status").is(status)
            );
        }

        if (startDate != null || endDate != null) {

            Criteria dateCriteria = Criteria.where("updated_at");

            if (startDate != null) {
                dateCriteria.gte(startDate);
            }

            if (endDate != null) {
                dateCriteria.lte(endDate);
            }

            criteriaList.add(dateCriteria);
        }

        Query query = new Query();

        if (!criteriaList.isEmpty()) {
            query.addCriteria(
                    new Criteria().andOperator(
                            criteriaList.toArray(new Criteria[0])
                    )
            );
        }

        long total = mongoTemplate.count(query, RefundRequest.class);

        query.with(pageable);

        List<RefundRequest> data =
                mongoTemplate.find(query, RefundRequest.class);

        return new PageImpl<>(data, pageable, total);
    }
}
