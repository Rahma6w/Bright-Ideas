package com.brightideas.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

/** Idea categories. The JSON form is the label used by the frontend ("Tech", "Art"...). */
public enum Category {
    TECH("Tech"),
    ART("Art"),
    MUSIC("Music"),
    SPORT("Sport"),
    BUSINESS("Business"),
    EDUCATION("Education"),
    SCIENCE("Science"),
    MEDICINE("Medicine"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @JsonValue
    public String label() {
        return label;
    }

    /** Case-insensitive lookup by label. Throws IllegalArgumentException for unknown values. */
    @JsonCreator
    public static Category fromLabel(String value) {
        return Arrays.stream(values())
                .filter(category -> category.label.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + value));
    }
}
