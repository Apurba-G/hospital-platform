package com.hospital.auth.constant;

public final class PasswordConstants {

    private PasswordConstants() {}

    public static final int MIN_LENGTH = 10;
    public static final int MAX_LENGTH = 128;
    public static final int HISTORY_SIZE = 5;
    public static final String PATTERN =
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{10,128}$";
}