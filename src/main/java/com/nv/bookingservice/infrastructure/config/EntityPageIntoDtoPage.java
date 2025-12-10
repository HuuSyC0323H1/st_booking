package com.nv.bookingservice.infrastructure.config;

import jakarta.annotation.Resource;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EntityPageIntoDtoPage {
    @Resource
    private ModelMapper modelMapper;

    public <D, T> Page<D> mapEntityPageIntoDtoPage(Page<T> entities, Function<T, D> converter, Pageable pageable) {
        List<D> dtoList = entities.getContent()
                .stream()
                .map(converter)
                .collect(Collectors.toList());
        Collections.shuffle(dtoList);
        // Tạo lại Page mới từ danh sách đã chuyển đổi
        return new PageImpl<>(dtoList, pageable, entities.getTotalElements());
    }

    public <D, T> Page<D> mapEntityPageIntoDtoPages(Page<T> entities, Function<T, D> converter, Pageable pageable) {
        List<D> dtoList = entities.getContent()
                .stream()
                .map(converter)
                .collect(Collectors.toList());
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
        return new PageImpl<>(dtoList.subList(startPage, endPage), pageable, dtoList.size());
    }

    public <D, T> Page<D> mapEntityPageIntoDtoPageFilter(Page<T> entities, Function<T, D> converter, Pageable pageable) {
        List<D> dtoList = entities.getContent()
                .stream()
                .map(converter).filter(Objects::nonNull)
                .collect(Collectors.toList());
        Collections.shuffle(dtoList);
        return new PageImpl<>(dtoList, pageable, entities.getTotalElements());
    }
}
