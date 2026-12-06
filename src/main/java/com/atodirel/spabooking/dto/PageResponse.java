package com.atodirel.spabooking.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * @author atodirel
 * @since 12/5/2026
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
