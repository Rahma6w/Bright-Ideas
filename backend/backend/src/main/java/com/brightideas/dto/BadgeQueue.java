package com.brightideas.dto;

import java.util.List;

/** Every badge request, newest first, with the number in each state. */
public record BadgeQueue(List<BadgeRequestResponse> items, int pending, int approved, int rejected) { }
