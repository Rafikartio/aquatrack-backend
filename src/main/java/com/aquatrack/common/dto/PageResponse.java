package com.aquatrack.common.dto;


import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
public class PageResponse<T>{

    private final List<T> content;
    private final int size;
    private final int totalPages;
    private final int number;
    private final boolean first;
    private final boolean last;
    private final boolean hasNext;
    private final boolean hasPrevious;
    private final long totalElements;
    private final boolean sorted;

    public PageResponse(Page<T> page) {
        this.content = page.getContent();
        this.size = page.getSize();
        this.totalPages = page.getTotalPages();
        this.number = page.getNumber();
        this.first = page.isFirst();
        this.last = page.isLast();
        this.hasNext = page.hasNext();
        this.hasPrevious = page.hasPrevious();
        this.totalElements = page.getTotalElements();
        this.sorted = page.getSort().isSorted();
    }
}
