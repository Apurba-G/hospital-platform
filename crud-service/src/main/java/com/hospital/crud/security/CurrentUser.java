// src/main/java/com/hospital/crud/security/CurrentUser.java
package com.hospital.crud.security;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.*;

/**
 * Shorthand for @AuthenticationPrincipal Jwt.
 * Usage: public ResponseEntity<?> endpoint(@CurrentUser Jwt jwt)
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal
public @interface CurrentUser {}