// src/main/java/com/hospital/crud/util/PageUtils.java
package com.hospital.crud.util;

import com.hospital.crud.constant.ApiConstants;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageUtils {

    private PageUtils() {}

    public static Pageable of(int page, int size, String sortBy, String direction) {
        int safeSize = Math.min(size, ApiConstants.MAX_PAGE_SIZE);
        Sort sort = Sort.by(
                "DESC".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC,
                sortBy != null ? sortBy : ApiConstants.DEFAULT_SORT_BY
        );
        return PageRequest.of(Math.max(page, 0), safeSize, sort);
    }

    public static Pageable defaultPage() {
        return PageRequest.of(0, ApiConstants.DEFAULT_PAGE_SIZE,
                Sort.by(Sort.Direction.ASC, ApiConstants.DEFAULT_SORT_BY));
    }
}