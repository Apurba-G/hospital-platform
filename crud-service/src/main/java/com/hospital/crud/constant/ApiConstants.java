// src/main/java/com/hospital/crud/constant/ApiConstants.java
package com.hospital.crud.constant;

public final class ApiConstants {

    private ApiConstants() {}

    public static final String API_V1            = "/api/v1";
    public static final String EMPLOYEES         = API_V1 + "/employees";
    public static final String DOCUMENTS         = "/documents";
    public static final String STATUS            = "/status";
    public static final String STATUS_HISTORY    = "/status-history";

    public static final int DEFAULT_PAGE_SIZE    = 20;
    public static final int MAX_PAGE_SIZE        = 100;
    public static final String DEFAULT_SORT_BY   = "lastName";
}