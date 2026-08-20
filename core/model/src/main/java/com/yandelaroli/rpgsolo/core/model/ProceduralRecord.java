package com.yandelaroli.rpgsolo.core.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ProceduralRecord {
    public static final int MAX_DETAILS = 12;

    private final int sequence;
    private final ProceduralContentType type;
    private final long contentSeed;
    private final String contentId;
    private final String title;
    private final String summary;
    private final LinkedHashMap<String, String> details;

    public ProceduralRecord(
            int sequence,
            ProceduralContentType type,
            long contentSeed,
            String contentId,
            String title,
            String summary,
            Map<String, String> details
    ) {
        if (sequence < 1) {
            throw new IllegalArgumentException("A sequência procedural precisa ser positiva.");
        }
        this.sequence = sequence;
        this.type = Objects.requireNonNull(type, "O tipo de conteúdo procedural é obrigatório.");
        this.contentSeed = contentSeed;
        this.contentId = requireText(contentId, 120, "O identificador procedural é obrigatório.");
        this.title = requireText(title, 160, "O título procedural é obrigatório.");
        this.summary = requireText(summary, 480, "O resumo procedural é obrigatório.");
        this.details = copyDetails(details);
    }

    public int getSequence() { return sequence; }
    public ProceduralContentType getType() { return type; }
    public long getContentSeed() { return contentSeed; }
    public String getContentId() { return contentId; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public Map<String, String> getDetails() { return Collections.unmodifiableMap(details); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ProceduralRecord)) return false;
        ProceduralRecord that = (ProceduralRecord) other;
        return sequence == that.sequence
                && contentSeed == that.contentSeed
                && type == that.type
                && contentId.equals(that.contentId)
                && title.equals(that.title)
                && summary.equals(that.summary)
                && details.equals(that.details);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequence, type, contentSeed, contentId, title, summary, details);
    }

    private static LinkedHashMap<String, String> copyDetails(Map<String, String> source) {
        Objects.requireNonNull(source, "Os detalhes procedurais são obrigatórios.");
        if (source.isEmpty() || source.size() > MAX_DETAILS) {
            throw new IllegalArgumentException(
                    "O conteúdo procedural precisa ter entre 1 e " + MAX_DETAILS + " detalhes."
            );
        }
        LinkedHashMap<String, String> copy = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : source.entrySet()) {
            String key = requireText(entry.getKey(), 80, "A chave de um detalhe não pode estar vazia.");
            String value = requireText(entry.getValue(), 320, "O valor de um detalhe não pode estar vazio.");
            copy.put(key, value);
        }
        return copy;
    }

    private static String requireText(String value, int maxLength, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        if (result.length() > maxLength) {
            throw new IllegalArgumentException(message + " Limite: " + maxLength + " caracteres.");
        }
        return result;
    }
}
