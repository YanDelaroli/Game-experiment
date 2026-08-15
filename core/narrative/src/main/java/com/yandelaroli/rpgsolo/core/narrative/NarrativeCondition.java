package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class NarrativeCondition {
    private static final NarrativeCondition ALWAYS = new NarrativeCondition(
            Collections.emptySet(), Collections.emptySet()
    );

    private final LinkedHashSet<String> requiredFlags;
    private final LinkedHashSet<String> forbiddenFlags;

    public NarrativeCondition(Set<String> requiredFlags, Set<String> forbiddenFlags) {
        this.requiredFlags = copy(requiredFlags, "As marcas exigidas são obrigatórias.");
        this.forbiddenFlags = copy(forbiddenFlags, "As marcas proibidas são obrigatórias.");
        LinkedHashSet<String> overlap = new LinkedHashSet<>(this.requiredFlags);
        overlap.retainAll(this.forbiddenFlags);
        if (!overlap.isEmpty()) {
            throw new IllegalArgumentException("Uma condição não pode exigir e proibir a mesma marca.");
        }
    }

    public static NarrativeCondition always() {
        return ALWAYS;
    }

    public static NarrativeCondition requires(String... flags) {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        if (flags != null) Collections.addAll(values, flags);
        return new NarrativeCondition(values, Collections.emptySet());
    }

    public boolean matches(NarrativeProgress progress) {
        Objects.requireNonNull(progress, "O progresso narrativo é obrigatório.");
        return progress.getFlags().containsAll(requiredFlags)
                && Collections.disjoint(progress.getFlags(), forbiddenFlags);
    }

    public Set<String> getRequiredFlags() { return Collections.unmodifiableSet(requiredFlags); }
    public Set<String> getForbiddenFlags() { return Collections.unmodifiableSet(forbiddenFlags); }

    private static LinkedHashSet<String> copy(Set<String> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String value : source) {
            result.add(NarrativeValidation.requireIdentifier(value, "A marca não pode estar vazia."));
        }
        return result;
    }
}
