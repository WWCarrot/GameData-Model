package com.gameinsight.common.api;

import java.util.List;

public record PageResponse<T>(List<T> items, long total, int page, int size, int totalPages) {

    public static <T> PageResponse<T> of(List<T> items, long total, int page, int size) {
        int totalPages = total == 0 ? 0 : (int) ((total + size - 1) / size);
        return new PageResponse<>(items, total, page, size, totalPages);
    }
}

