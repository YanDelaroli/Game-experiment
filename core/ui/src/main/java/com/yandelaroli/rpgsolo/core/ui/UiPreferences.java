package com.yandelaroli.rpgsolo.core.ui;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Objects;

/** Armazena apenas preferências visuais; não participa do slot nem da campanha. */
public final class UiPreferences {
    private static final String FILE_NAME = "interface_preferences";
    private static final String KEY_TEXT_SCALE = "text_scale";
    private static final String KEY_HIGH_CONTRAST = "high_contrast";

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
                preferences.getBoolean(KEY_HIGH_CONTRAST, false)
        );
    }

    public void save(UiAccessibilitySettings settings) {
        Objects.requireNonNull(settings);
        preferences.edit()
                .putString(KEY_TEXT_SCALE, settings.getTextScale().name())
                .putBoolean(KEY_HIGH_CONTRAST, settings.isHighContrast())
                .apply();
    }

    static UiAccessibilitySettings read(Context context) {
        return new UiPreferences(context).load();
    }
}
