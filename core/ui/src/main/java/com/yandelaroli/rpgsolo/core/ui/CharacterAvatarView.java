package com.yandelaroli.rpgsolo.core.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import com.yandelaroli.rpgsolo.core.model.Appearance;

public final class CharacterAvatarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Appearance appearance = Appearance.defaultAppearance();

    public CharacterAvatarView(Context context) {
        super(context);
        setBackground(UiKit.tintedBackground(
                context,
                UiKit.surfaceAltColor(context),
                UiKit.primaryDarkColor(context),
                14
        ));
        setContentDescription("Prévia 2D da aparência do personagem");
    }

    public void setAppearance(Appearance appearance) {
        this.appearance = appearance;
        setContentDescription(
                "Aparência do personagem. Corpo " + appearance.getBodyType()
                        + ", pele " + appearance.getSkinTone()
                        + ", cabelo " + appearance.getHairStyle()
                        + ", cor " + appearance.getHairColor()
        );
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredWidth = UiKit.dp(getContext(), 180);
        int desiredHeight = UiKit.dp(getContext(), 210);
        setMeasuredDimension(resolveSize(desiredWidth, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float unit = Math.min(getWidth(), getHeight()) / 10f;
        float headY = getHeight() * 0.29f;
        float bodyWidth = bodyWidth(unit);

        paint.setColor(Color.parseColor(appearance.getSkinTone().getColorHex()));
        canvas.drawCircle(centerX, headY, unit * 1.35f, paint);

        drawHair(canvas, centerX, headY, unit);

        paint.setColor(Color.rgb(62, 92, 113));
        RectF torso = new RectF(
                centerX - bodyWidth,
                headY + unit * 1.2f,
                centerX + bodyWidth,
                headY + unit * 4.1f
        );
        canvas.drawRoundRect(torso, unit * 0.5f, unit * 0.5f, paint);

        paint.setColor(Color.rgb(38, 49, 61));
        float legTop = torso.bottom - unit * 0.2f;
        canvas.drawRoundRect(new RectF(centerX - bodyWidth, legTop, centerX - unit * 0.15f, legTop + unit * 2.1f), unit * 0.3f, unit * 0.3f, paint);
        canvas.drawRoundRect(new RectF(centerX + unit * 0.15f, legTop, centerX + bodyWidth, legTop + unit * 2.1f), unit * 0.3f, unit * 0.3f, paint);

        paint.setColor(UiKit.primaryColor(getContext()));
        canvas.drawRect(centerX - bodyWidth, torso.centerY(), centerX + bodyWidth, torso.centerY() + unit * 0.25f, paint);
    }

    private void drawHair(Canvas canvas, float centerX, float headY, float unit) {
        if (appearance.getHairStyle() == Appearance.HairStyle.SHAVED) {
            return;
        }
        paint.setColor(Color.parseColor(appearance.getHairColor().getColorHex()));
        RectF crown = new RectF(centerX - unit * 1.35f, headY - unit * 1.5f, centerX + unit * 1.35f, headY + unit * 0.15f);
        canvas.drawArc(crown, 180f, 180f, true, paint);

        if (appearance.getHairStyle() == Appearance.HairStyle.LONG) {
            canvas.drawRoundRect(new RectF(centerX - unit * 1.45f, headY, centerX - unit * 0.85f, headY + unit * 2.3f), unit * 0.2f, unit * 0.2f, paint);
            canvas.drawRoundRect(new RectF(centerX + unit * 0.85f, headY, centerX + unit * 1.45f, headY + unit * 2.3f), unit * 0.2f, unit * 0.2f, paint);
        } else if (appearance.getHairStyle() == Appearance.HairStyle.BRAIDED) {
            for (int index = 0; index < 4; index++) {
                canvas.drawCircle(centerX + unit * 1.15f, headY + unit * (0.45f + index * 0.55f), unit * 0.32f, paint);
            }
        }
    }

    private float bodyWidth(float unit) {
        switch (appearance.getBodyType()) {
            case LIGHT: return unit * 1.25f;
            case ROBUST: return unit * 2.0f;
            default: return unit * 1.6f;
        }
    }
}
