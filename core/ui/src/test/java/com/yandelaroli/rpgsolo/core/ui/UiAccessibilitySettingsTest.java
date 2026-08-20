package com.yandelaroli.rpgsolo.core.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UiAccessibilitySettingsTest {
    @Test
    public void defaultsUseStandardTextAndRegularPalette() {
        UiAccessibilitySettings settings = UiAccessibilitySettings.defaults();

        assertEquals(UiAccessibilitySettings.TextScale.STANDARD, settings.getTextScale());
        assertEquals(1.0f, settings.getTextMultiplier(), 0.001f);
        assertFalse(settings.isHighContrast());
        assertTrue(settings.isAudioEnabled());
        assertFalse(settings.isReducedMotion());
    }

    @Test
    public void restoresEverySupportedTextScale() {
        for (UiAccessibilitySettings.TextScale scale : UiAccessibilitySettings.TextScale.values()) {
            UiAccessibilitySettings restored = UiAccessibilitySettings.restore(scale.name(), true);
            assertEquals(scale, restored.getTextScale());
            assertTrue(restored.isHighContrast());
        }
    }

    @Test
    public void invalidStoredScaleFallsBackWithoutDiscardingContrast() {
        UiAccessibilitySettings restored = UiAccessibilitySettings.restore("REMOVED_SCALE", true);

        assertEquals(UiAccessibilitySettings.TextScale.STANDARD, restored.getTextScale());
        assertTrue(restored.isHighContrast());
    }

    @Test
    public void changesProduceNewImmutableSnapshots() {
        UiAccessibilitySettings original = UiAccessibilitySettings.defaults();
        UiAccessibilitySettings large = original.withTextScale(
                UiAccessibilitySettings.TextScale.EXTRA_LARGE
        );
        UiAccessibilitySettings contrast = large.withHighContrast(true);
        UiAccessibilitySettings quiet = contrast.withAudioEnabled(false);
        UiAccessibilitySettings reduced = quiet.withReducedMotion(true);

        assertEquals(UiAccessibilitySettings.TextScale.STANDARD, original.getTextScale());
        assertFalse(original.isHighContrast());
        assertEquals(1.30f, large.getTextMultiplier(), 0.001f);
        assertFalse(large.isHighContrast());
        assertTrue(contrast.isHighContrast());
        assertFalse(quiet.isAudioEnabled());
        assertTrue(reduced.isReducedMotion());
        assertTrue(reduced.isHighContrast());
        assertEquals(UiAccessibilitySettings.TextScale.EXTRA_LARGE, reduced.getTextScale());
        assertNotEquals(original, reduced);
    }

    @Test
    public void oldPreferencesGainSafeMediaDefaults() {
        UiAccessibilitySettings restored = UiAccessibilitySettings.restore("LARGE", true);

        assertEquals(UiAccessibilitySettings.TextScale.LARGE, restored.getTextScale());
        assertTrue(restored.isHighContrast());
        assertTrue(restored.isAudioEnabled());
        assertFalse(restored.isReducedMotion());
    }

    @Test
    public void textScalesAreMonotonicAndHaveLabels() {
        float previous = 0f;
        for (UiAccessibilitySettings.TextScale scale : UiAccessibilitySettings.TextScale.values()) {
            assertTrue(scale.getMultiplier() > previous);
            assertFalse(scale.getDisplayName().isEmpty());
            previous = scale.getMultiplier();
        }
    }
}
