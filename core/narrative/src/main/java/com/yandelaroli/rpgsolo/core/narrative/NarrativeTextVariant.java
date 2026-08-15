package com.yandelaroli.rpgsolo.core.narrative;

import java.util.Objects;

public final class NarrativeTextVariant {
    private final NarrativeCondition condition;
    private final String text;

    public NarrativeTextVariant(NarrativeCondition condition, String text) {
        this.condition = Objects.requireNonNull(condition, "A condição da variante é obrigatória.");
        this.text = NarrativeValidation.requireText(text, "O texto da variante é obrigatório.");
    }

    public NarrativeCondition getCondition() { return condition; }
    public String getText() { return text; }
}
