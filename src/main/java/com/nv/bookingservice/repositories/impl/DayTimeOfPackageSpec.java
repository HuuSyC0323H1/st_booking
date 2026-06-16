package com.nv.bookingservice.repositories.impl;

import com.nv.bookingservice.api.forms.product.MonthPriceForm;
import com.nv.bookingservice.model.product.DayTimeOfPackage;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DayTimeOfPackageSpec {

    public static Specification<DayTimeOfPackage> byProductAndMonths(
            Long productId,
            List<MonthPriceForm.DateForm> dates
    ) {
        return (root, query, cb) -> {
            Objects.requireNonNull(query).distinct(true);

            Fetch<?, ?> pppsFetch = root.fetch("productPackageProgramStage", JoinType.LEFT);
            Fetch<?, ?> ppkFetch = pppsFetch.fetch("productPackage", JoinType.LEFT);
            Join<?, ?> ppps = (Join<?, ?>) pppsFetch;
            Join<?, ?> ppp  = ppps.join("productPackageProgram");
            Join<?, ?> p    = ppp.join("product");

            List<Predicate> base = List.of(
                    cb.equal(p.get("id"), productId),
                    cb.equal(p.get("status"), 2),
                    cb.isTrue(p.get("isShow")),
                    cb.equal(ppp.get("status"), 2)
            );

            List<Predicate> monthPredicates = new ArrayList<>();

            for (MonthPriceForm.DateForm d : dates) {
                LocalDate monthStart = LocalDate.of(d.getYear(), d.getMonth(), 1);
                LocalDate monthEnd   = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

                monthPredicates.add(
                        cb.and(
                                cb.lessThanOrEqualTo(root.get("startDate"), monthEnd),
                                cb.greaterThanOrEqualTo(root.get("endDate"), monthStart)
                        )
                );
            }

            return cb.and(
                    cb.and(base.toArray(new Predicate[0])),
                    cb.or(monthPredicates.toArray(new Predicate[0]))
            );
        };
    }
}