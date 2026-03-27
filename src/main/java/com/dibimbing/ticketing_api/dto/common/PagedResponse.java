package com.dibimbing.ticketing_api.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class PagedResponse<T> {
    private List<T> items;
    private PageMeta meta;
}
