package com.nv.bookingservice.infrastructure.config;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class EntityPageIntoDtoPage {

    public <D, T> Page<D> mapFilterEntityPageIntoDtoPages(Page<T> entities, Predicate<T> filter, Function<T, D> converter, Comparator<D> comparator, Pageable pageable) {
        Stream<D> stream = entities.getContent().stream()
                .filter(filter != null ? filter : t -> true)
                .map(converter).filter(Objects::nonNull);

        if (comparator != null) {
            stream = stream.sorted(comparator);
        }
        List<D> dtoList = stream.toList();
        int startPage = (int) pageable.getOffset();
        int endPage = Math.min(startPage + pageable.getPageSize(), dtoList.size());
        if (startPage >= dtoList.size()) {
            return new PageImpl<>(dtoList.subList(0, dtoList.size()), pageable, dtoList.size());
        }
        return new PageImpl<>(dtoList.subList(startPage, endPage), pageable, entities.getTotalElements());
    }

    public <D, T> Page<D> mapEntityPageIntoDtoPages(Page<T> entities, Function<T, D> converter, Pageable pageable) {
        List<D> dtoList = entities.getContent()
                .stream()
                .map(converter)
                .toList();
        return new PageImpl<>(dtoList, pageable, entities.getTotalElements());
    }

    public <D, T> Page<D> mapEntityPageIntoDtoPageNew(List<T> entities, Function<T, D> converter, Pageable pageable) {
        List<D> dtoList = entities
                .stream()
                .map(converter)
                .collect(Collectors.toList());
        Collections.shuffle(dtoList);
        int startPage = (int) pageable.getOffset();
        int endPage = Math.min(startPage + pageable.getPageSize(), dtoList.size());
        if (startPage >= dtoList.size()) {
            return new PageImpl<>(dtoList.subList(0, dtoList.size()), pageable, dtoList.size());
        }
        return new PageImpl<>(dtoList.subList(startPage, endPage), pageable, dtoList.size());
    }
}
