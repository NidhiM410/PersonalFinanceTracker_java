package com.example.financetracker.model;

import java.util.List;

public class AwarenessTopic {

    private final String title;
    private final String category;
    private final String summary;
    private final List<String> keyPoints;
    private final String source;

    public AwarenessTopic(String title, String category, String summary,
                          List<String> keyPoints, String source) {
        this.title = title;
        this.category = category;
        this.summary = summary;
        this.keyPoints = keyPoints;
        this.source = source;
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getSummary() { return summary; }
    public List<String> getKeyPoints() { return keyPoints; }
    public String getSource() { return source; }

    // True if the search word appears in the title, summary, or any key point
    public boolean matches(String query) {
        String q = query.toLowerCase();
        if (title.toLowerCase().contains(q)) return true;
        if (summary.toLowerCase().contains(q)) return true;
        for (String point : keyPoints) {
            if (point.toLowerCase().contains(q)) return true;
        }
        return false;
    }
}
