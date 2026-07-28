package com.hospital.auth.util;

import com.hospital.auth.security.SecurityConstants;
import org.springframework.util.StringUtils;

public final class JwtUtils {

    private JwtUtils() {}

    public static String stripBearerPrefix(String header) {
        if (StringUtils.hasText(header) && header.startsWith(SecurityConstants.BEARER_PREFIX)) {
            return header.substring(SecurityConstants.BEARER_PREFIX.length());
        }
        return header;
    }
}