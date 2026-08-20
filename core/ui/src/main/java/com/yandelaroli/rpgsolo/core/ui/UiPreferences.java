package com.yandelaroli.rpgsolo.core.ui;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Objects;

/** Armazena preferências locais de apresentação; não participa do slot nem da campanha. */
public final class UiPreferences {
    private static final String FILE_NAME = "interface_preferences";
    private static final String KEY_TEXT_SCALE = "text_scale";
    private static final String KEY_HIGH_CONTRAST = "high_contrast";
    private static final String KEY_AUDIO_ENABLED = "audio_enabled";
    private static final String KEY_REDUCED_MOTION = "reduced_motion";

    private final SharedPreferences preferences;

    public UiPreferences(Context context) {
        Objects.requireNonNull(context);
        preferences = context.getApplicationContext().getSharedPreferences(
                FILE_NAME,
                Context.MODE_PRIVATE
        );
    }

    public UiAccessibilitySettings load() {
        return UiAccessibilitySettings.restore(
                preferences.getString(
                        KEY_TEXT_SCALE,
                        UiAccessibilitySettings.TextScale.STANDARD.name()
                ),
                preferences.getBoolean(KEY_HIGH_CONTRAST, false),
                preferences.getBoolean(KEY_AUDIO_ENABLED, true),
                preferences.getBoolean(KEY_REDUCED_MOTION, false)
        );
    }

    public void save(UiAccessibilitySettings settings) {
        Objects.requireNonNull(settings);
        preferences.edit()
                .putString(KEY_TEXT_SCALE, settings.getTextScale().name())
                .putBoolean(KEY_HIGH_CONTRAST, settings.isHighContrast())
                .putBoolean(KEY_AUDIO_ENABLED, settings.isAudioEnabled())
                .putBoolean(KEY_REDUCED_MOTION, settings.isReducedMotion())
                .apply();
    }

    static UiAccessibilitySettings read(Context context) {
        return new UiPreferences(context).load();
    }
}
