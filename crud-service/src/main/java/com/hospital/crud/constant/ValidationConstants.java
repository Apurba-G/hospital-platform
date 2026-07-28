// src/main/java/com/hospital/crud/constant/ValidationConstants.java
package com.hospital.crud.constant;

public final class ValidationConstants {

    private ValidationConstants() {}

    public static final int NAME_MAX_LENGTH        = 100;
    public static final int EMAIL_MAX_LENGTH       = 150;
    public static final int CODE_MAX_LENGTH        = 50;
    public static final int DEPARTMENT_MAX_LENGTH  = 100;
    public static final int DESIGNATION_MAX_LENGTH = 100;
    public static final int REASON_MAX_LENGTH      = 255;
    public static final int FILE_REF_MAX_LENGTH    = 512;
    public static final int DOC_TYPE_MAX_LENGTH    = 80;

    public static final String EMPLOYEE_CODE_PATTERN = "^EMP-\\d{4,}$";
    public static final String EMPLOYEE_CODE_MSG =
            "Employee code must follow the format EMP-XXXX (e.g. EMP-1042)";
}