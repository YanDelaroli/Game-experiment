package com.yandelaroli.rpgsolo.core.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class UiKit {
    public static final int COLOR_BACKGROUND = Color.rgb(20, 24, 31);
    public static final int COLOR_SURFACE = Color.rgb(34, 40, 50);
    public static final int COLOR_SURFACE_ALT = Color.rgb(45, 53, 65);
    public static final int COLOR_PRIMARY = Color.rgb(211, 153, 62);
    public static final int COLOR_PRIMARY_DARK = Color.rgb(142, 92, 34);
    public static final int COLOR_TEXT = Color.rgb(244, 239, 227);
    public static final int COLOR_MUTED = Color.rgb(177, 185, 197);
    public static final int COLOR_DANGER = Color.rgb(169, 65, 63);
    public static final int COLOR_SUCCESS = Color.rgb(77, 153, 102);

    private UiKit() {}

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static ScrollView scrollScreen(Context context) {
        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(backgroundColor(context));
        scrollView.setScrollbarFadingEnabled(false);
        scrollView.setContentDescription("Conteúdo rolável");
        return scrollView;
    }

    public static LinearLayout verticalContainer(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 20);
        layout.setPadding(padding, padding, padding, dp(context, 32));
        layout.setBackgroundColor(backgroundColor(context));
        return layout;
    }

    public static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 16);
        card.setPadding(padding, padding, padding, padding);
        GradientDrawable background = new GradientDrawable();
        background.setColor(surfaceColor(context));
        background.setCornerRadius(dp(context, 12));
        background.setStroke(dp(context, 1), surfaceAltColor(context));
        card.setBackground(background);
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(context, 8), 0, dp(context, 8));
        card.setLayoutParams(params);
        return card;
    }

    public static TextView title(Context context, String text) {
        TextView view = text(context, text, 30, textColor(context));
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setPadding(0, dp(context, 8), 0, dp(context, 8));
        markHeading(view);
        return view;
    }

    public static TextView subtitle(Context context, String text) {
        TextView view = text(context, text, 16, mutedColor(context));
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setPadding(0, 0, 0, dp(context, 16));
        return view;
    }

    public static TextView sectionTitle(Context context, String text) {
        TextView view = text(context, text, 19, primaryColor(context));
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(context, 12), 0, dp(context, 6));
        markHeading(view);
        return view;
    }

    public static TextView body(Context context, String text) {
        TextView view = text(context, text, 15, textColor(context));
        view.setLineSpacing(0f, 1.15f);
        return view;
    }

    public static TextView muted(Context context, String text) {
        return text(context, text, 14, mutedColor(context));
    }

    public static TextView label(Context context, String text) {
        TextView view = text(context, text, 14, mutedColor(context));
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(context, 8), 0, dp(context, 4));
        return view;
    }

    public static EditText textInput(Context context, String hint) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setHintTextColor(mutedColor(context));
        input.setTextColor(textColor(context));
        input.setTextSize(scaledSp(context, 16));
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setBackground(tintedBackground(
                context,
                surfaceAltColor(context),
                primaryDarkColor(context),
                8
        ));
        int padding = dp(context, 12);
        input.setPadding(padding, padding, padding, padding);
        input.setMinHeight(dp(context, 48));
        input.setContentDescription(hint);
        input.setLayoutParams(matchWrap());
        return input;
    }

    public static Button primaryButton(Context context, String text) {
        return button(context, text, primaryColor(context), primaryButtonTextColor(context));
    }

    public static Button secondaryButton(Context context, String text) {
        return button(context, text, surfaceAltColor(context), textColor(context));
    }

    public static Button dangerButton(Context context, String text) {
        return button(context, text, dangerColor(context), Color.WHITE);
    }

    public static View spacer(Context context, int heightDp) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(context, heightDp)));
        return view;
    }

    public static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    public static GradientDrawable tintedBackground(Context context, int color, int strokeColor, int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(context, radiusDp));
        background.setStroke(dp(context, 1), strokeColor);
        return background;
    }

    private static TextView text(Context context, String text, int sizeSp, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(scaledSp(context, sizeSp));
        view.setTextColor(color);
        view.setLayoutParams(matchWrap());
        return view;
    }

    private static Button button(Context context, String text, int backgroundColor, int textColor) {
        Button button = new Button(context);
        button.setText(text);
        button.setContentDescription(text.replace('\n', ' '));
        button.setTextColor(textColor);
        button.setTextSize(scaledSp(context, 15));
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(tintedBackground(context, backgroundColor, backgroundColor, 10));
        int padding = dp(context, 12);
        button.setPadding(padding, padding, padding, padding);
        button.setMinHeight(dp(context, 48));
        button.setMinWidth(dp(context, 48));
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(context, 5), 0, dp(context, 5));
        button.setLayoutParams(params);
        return button;
    }

    public static float scaledSp(Context context, float baseSp) {
        return baseSp * UiPreferences.read(context).getTextMultiplier();
    }

    public static int backgroundColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.BLACK : COLOR_BACKGROUND;
    }

    public static int surfaceColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(14, 14, 14) : COLOR_SURFACE;
    }

    public static int surfaceAltColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(38, 38, 38) : COLOR_SURFACE_ALT;
    }

    public static int primaryColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(255, 209, 102) : COLOR_PRIMARY;
    }

    public static int primaryDarkColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(174, 121, 42) : COLOR_PRIMARY_DARK;
    }

    public static int textColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.WHITE : COLOR_TEXT;
    }

    public static int mutedColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(225, 225, 225) : COLOR_MUTED;
    }

    public static int dangerColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(235, 78, 78) : COLOR_DANGER;
    }

    public static int successColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.rgb(89, 222, 137) : COLOR_SUCCESS;
    }

    public static boolean isReducedMotion(Context context) {
        return UiPreferences.read(context).isReducedMotion();
    }

    public static boolean isAudioEnabled(Context context) {
        return UiPreferences.read(context).isAudioEnabled();
    }

    private static int primaryButtonTextColor(Context context) {
        return UiPreferences.read(context).isHighContrast() ? Color.BLACK : Color.rgb(31, 28, 22);
    }

    private static void markHeading(TextView view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) view.setAccessibilityHeading(true);
    }
}
