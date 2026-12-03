package com.brightideas.service;

import com.brightideas.exception.BadRequestException;
import java.util.Arrays;

public enum FeedSort {
    HOT("hot"),
    NEW("new"),
    TOP("top");

    private final String id;

    FeedSort(String id) {
        this.id = id;
    }

    public static FeedSort fromId(String id) {
        return Arrays.stream(values())
                .filter(sort -> sort.id.equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unknown sort: " + id + " (use hot, new or top)."));
    }
}
