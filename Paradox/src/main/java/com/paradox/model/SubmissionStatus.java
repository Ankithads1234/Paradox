package com.paradox.model;

public enum SubmissionStatus {

    ON_TIME,
    LATE,
    MISSING;

    public String toDbValue() {
        return name();
    }

    public static SubmissionStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        for (SubmissionStatus s : values()) {
            if (s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return null;
    }
}
