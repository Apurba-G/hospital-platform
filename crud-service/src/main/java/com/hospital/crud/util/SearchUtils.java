// src/main/java/com/hospital/crud/util/SearchUtils.java
package com.hospital.crud.util;

public final class SearchUtils {

    private SearchUtils() {}

    public static String likePattern(String term) {
        if (term == null || term.isBlank()) return null;
        return "%" + term.trim().toLowerCase() + "%";
    }

    public static String safeLikePattern(String term) {
        if (term == null || term.isBlank()) return null;
        return "%" + term.trim().toLowerCase()
                .replace("%", "\\%")
                .replace("_", "\\_") + "%";
    }
}