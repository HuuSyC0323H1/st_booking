package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.RefundRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Tieppv
 * @date 5/16/2026 - 10:47 AM
 * Description:
 */
@Repository
public interface RefundRequestRepository extends MongoRepository<RefundRequest, String>, RefundRequestRepositoryCustom {
    boolean existsByRequestCode(String code);

    String findTopByRequestCodeRegexOrderByRequestCodeDesc(String regex);

    boolean existsByOrderCode(String orderCode);

    RefundRequest findByOrderCode(String orderCode);
}
