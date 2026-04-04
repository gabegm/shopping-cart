package com.shoppingcart.dto.response;

import java.util.List;

public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> of(List<T> all, int page, int size) {
        int total = all.size();
        int from  = (int) Math.min((long) page * size, total);
        int to    = (int) Math.min((long) from + size, total);
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) total / size);
        return new PageResponse<>(all.subList(from, to), page, size, total, totalPages);
    }
}
