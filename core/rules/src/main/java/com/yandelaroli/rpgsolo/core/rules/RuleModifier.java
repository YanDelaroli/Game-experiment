package com.yandelaroli.rpgsolo.core.rules;

import java.util.Objects;

public final class RuleModifier {
    private final ModifierSource source;
    private final String label;
    private final int value;

    public RuleModifier(ModifierSource source, String label, int value) {
        this.source = Objects.requireNonNull(source, "A origem do modificador é obrigatória.");
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("O modificador precisa de uma descrição.");
        }
        this.label = label.trim();
        this.value = value;
    }

    public ModifierSource getSource() {
        return source;
    }

    public String getLabel() {
        return label;
    }

    public int getValue() {
        return value;
    }
}
