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

        assertEquals(UiAccessibilitySettings.TextScale.STANDARD, original.getTextScale());
        assertFalse(original.isHighContrast());
        assertEquals(1.30f, large.getTextMultiplier(), 0.001f);
        assertFalse(large.isHighContrast());
        assertTrue(contrast.isHighContrast());
        assertNotEquals(original, contrast);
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
