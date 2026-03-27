package com.dibimbing.ticketing_api.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class PageMeta {
    private int currentPage;
    private int totalPages;
    private long totalItems;
    private int limit;
}
