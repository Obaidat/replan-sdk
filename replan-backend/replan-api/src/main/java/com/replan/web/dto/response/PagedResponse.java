package com.replan.web.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Getter
@Builder
public class PagedResponse<T> {
    private List<T> items;
    private long total;
    private int page;
    private int pageSize;
    private int totalPages;

    public static <E, T> PagedResponse<T> of(Page<E> page, Function<E, T> mapper) {
        return PagedResponse.<T>builder()
                .items(page.getContent().stream().map(mapper).toList())
                .total(page.getTotalElements())
                .page(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalPages(page.getTotalPages())
                .build();
    }
}
