package com.example.financetracker.model;

public class Suggestion {

    public enum Type {
        WARNING,
        IMPROVEMENT,
        SAVINGS_OPTION
    }

    private final Type type;
    private final String title;
    private final String message;

    public Suggestion(Type type, String title, String message) {
        this.type = type;
        this.title = title;
        this.message = message;
    }

    public Type getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
}
