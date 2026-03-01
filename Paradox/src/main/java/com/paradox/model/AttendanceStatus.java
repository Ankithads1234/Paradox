package com.paradox.model;

public enum AttendanceStatus {

    PRESENT,
    ABSENT;

    public String toDbValue() {
        return name();
    }

    public static AttendanceStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        for (AttendanceStatus s : values()) {
            if (s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return null;
    }
}
