package com.brightideas.entity;

/** Badges shown on "Reputation & badges". The rules that award them live in BadgeService. */
public enum Badge {
    FIRST_IDEA("first-idea", "First idea", "Shared your first idea."),
    IDEA_MAKER("idea-maker", "Idea maker", "Shared five ideas."),
    CONVERSATIONALIST("conversationalist", "Conversationalist", "Wrote ten replies."),
    CROWD_FAVOURITE("crowd-favourite", "Crowd favourite", "One of your ideas reached 100 engagement."),
    GENEROUS("generous", "Generous spark", "Gave credits to another maker."),
    RISING_STAR("rising-star", "Rising star", "Reached 1,000 reputation.");

    private final String id;
    private final String label;
    private final String description;

    Badge(String id, String label, String description) {
        this.id = id;
        this.label = label;
        this.description = description;
    }

    public String id() {
        return id;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }
}
