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
    private final boolean audioEnabled;
    private final boolean reducedMotion;

    public UiAccessibilitySettings(TextScale textScale, boolean highContrast) {
        this(textScale, highContrast, true, false);
    }

    public UiAccessibilitySettings(
            TextScale textScale,
            boolean highContrast,
            boolean audioEnabled,
            boolean reducedMotion
    ) {
        this.textScale = Objects.requireNonNull(textScale, "O tamanho do texto é obrigatório.");
        this.highContrast = highContrast;
        this.audioEnabled = audioEnabled;
        this.reducedMotion = reducedMotion;
    }

    public static UiAccessibilitySettings defaults() {
        return new UiAccessibilitySettings(TextScale.STANDARD, false, true, false);
    }

    public static UiAccessibilitySettings restore(String textScaleName, boolean highContrast) {
        return restore(textScaleName, highContrast, true, false);
    }

    public static UiAccessibilitySettings restore(
            String textScaleName,
            boolean highContrast,
            boolean audioEnabled,
            boolean reducedMotion
    ) {
        TextScale scale;
        try {
            scale = TextScale.valueOf(textScaleName == null ? "" : textScaleName.trim());
        } catch (IllegalArgumentException error) {
            scale = TextScale.STANDARD;
        }
        return new UiAccessibilitySettings(scale, highContrast, audioEnabled, reducedMotion);
    }

    public TextScale getTextScale() { return textScale; }
    public float getTextMultiplier() { return textScale.getMultiplier(); }
    public boolean isHighContrast() { return highContrast; }
    public boolean isAudioEnabled() { return audioEnabled; }
    public boolean isReducedMotion() { return reducedMotion; }

    public UiAccessibilitySettings withTextScale(TextScale scale) {
        return new UiAccessibilitySettings(scale, highContrast, audioEnabled, reducedMotion);
    }

    public UiAccessibilitySettings withHighContrast(boolean enabled) {
        return new UiAccessibilitySettings(textScale, enabled, audioEnabled, reducedMotion);
    }

    public UiAccessibilitySettings withAudioEnabled(boolean enabled) {
        return new UiAccessibilitySettings(textScale, highContrast, enabled, reducedMotion);
    }

    public UiAccessibilitySettings withReducedMotion(boolean enabled) {
        return new UiAccessibilitySettings(textScale, highContrast, audioEnabled, enabled);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof UiAccessibilitySettings)) return false;
        UiAccessibilitySettings that = (UiAccessibilitySettings) other;
        return highContrast == that.highContrast
                && audioEnabled == that.audioEnabled
                && reducedMotion == that.reducedMotion
                && textScale == that.textScale;
    }

    @Override
    public int hashCode() {
        return Objects.hash(textScale, highContrast, audioEnabled, reducedMotion);
    }
}
