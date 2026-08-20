package com.yandelaroli.rpgsolo.core.ui;

import java.util.Objects;

/** Preferências pequenas, offline e independentes do save da jornada. */
public final class UiAccessibilitySettings {
    public enum TextScale {
        STANDARD("Padrão", 1.0f),
        LARGE("Grande", 1.15f),
        EXTRA_LARGE("Muito grande", 1.30f);

        private final String displayName;
        private final float multiplier;

        TextScale(String displayName, float multiplier) {
            this.displayName = displayName;
            this.multiplier = multiplier;
        }

        public String getDisplayName() { return displayName; }
        public float getMultiplier() { return multiplier; }
    }

    private final TextScale textScale;
    private final boolean highContrast;

    public UiAccessibilitySettings(TextScale textScale, boolean highContrast) {
        this.textScale = Objects.requireNonNull(textScale, "O tamanho do texto é obrigatório.");
        this.highContrast = highContrast;
    }

    public static UiAccessibilitySettings defaults() {
        return new UiAccessibilitySettings(TextScale.STANDARD, false);
    }

    public static UiAccessibilitySettings restore(String textScaleName, boolean highContrast) {
        TextScale scale;
        try {
            scale = TextScale.valueOf(textScaleName == null ? "" : textScaleName.trim());
        } catch (IllegalArgumentException error) {
            scale = TextScale.STANDARD;
        }
        return new UiAccessibilitySettings(scale, highContrast);
    }

    public TextScale getTextScale() { return textScale; }
    public float getTextMultiplier() { return textScale.getMultiplier(); }
    public boolean isHighContrast() { return highContrast; }

    public UiAccessibilitySettings withTextScale(TextScale scale) {
        return new UiAccessibilitySettings(scale, highContrast);
    }

    public UiAccessibilitySettings withHighContrast(boolean enabled) {
        return new UiAccessibilitySettings(textScale, enabled);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof UiAccessibilitySettings)) return false;
        UiAccessibilitySettings that = (UiAccessibilitySettings) other;
        return highContrast == that.highContrast && textScale == that.textScale;
    }

    @Override
    public int hashCode() {
        return Objects.hash(textScale, highContrast);
    }
}
