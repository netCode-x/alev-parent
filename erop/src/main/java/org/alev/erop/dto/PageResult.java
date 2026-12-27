package org.alev.erop.dto;

import java.util.List;

public record PageResult<T>(
        List<T> list,
        long total,
        int page,
        int pageSize,
        int totalPages
) {

    public static <T> PageResult<T> of(List<T> list, long total, int page, int pageSize, int totalPages) {
        return new PageResult<>(list, total, page, pageSize, totalPages);
    }

    public static <T> PageResult<T> empty(int page, int pageSize) {
        return new PageResult<>(List.of(), 0L, page, pageSize, 0);
    }
}