package com.dibimbing.ticketing_api.util;

import com.dibimbing.ticketing_api.dto.common.PageMeta;
import org.springframework.data.domain.Page;

public final class PageUtil {

    private PageUtil() {
    }

    public static PageMeta fromPage(Page<?> page) {
        return PageMeta.builder()
                .currentPage(page.getNumber() + 1)
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .limit(page.getSize())
                .build();
    }
}
