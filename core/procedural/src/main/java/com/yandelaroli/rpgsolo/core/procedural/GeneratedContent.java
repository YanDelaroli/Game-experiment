package com.yandelaroli.rpgsolo.core.procedural;

import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class GeneratedContent {
    private final ProceduralContentType type;
    private final String id;
    private final String title;
    private final String summary;
    private final LinkedHashMap<String, String> details;

    public GeneratedContent(
            ProceduralContentType type,
            String id,
            String title,
            String summary,
            Map<String, String> details
    ) {
        ProceduralRecord validated = new ProceduralRecord(
                1, type, 1L, id, title, summary, details
        );
        this.type = validated.getType();
        this.id = validated.getContentId();
        this.title = validated.getTitle();
        this.summary = validated.getSummary();
        this.details = new LinkedHashMap<>(validated.getDetails());
    }

    public ProceduralRecord toRecord(int sequence, long contentSeed) {
        return new ProceduralRecord(sequence, type, contentSeed, id, title, summary, details);
    }

    public ProceduralContentType getType() { return type; }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public Map<String, String> getDetails() { return Collections.unmodifiableMap(details); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GeneratedContent)) return false;
        GeneratedContent that = (GeneratedContent) other;
        return type == that.type
                && id.equals(that.id)
                && title.equals(that.title)
                && summary.equals(that.summary)
                && details.equals(that.details);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, id, title, summary, details);
    }
}
