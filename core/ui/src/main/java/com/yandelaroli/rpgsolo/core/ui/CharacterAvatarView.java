package com.yandelaroli.rpgsolo.core.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import com.yandelaroli.rpgsolo.core.media.IsometricAnimation;
import com.yandelaroli.rpgsolo.core.media.IsometricCharacterRenderer;
import com.yandelaroli.rpgsolo.core.model.Appearance;

import java.util.Objects;

/** Retrato isométrico com modelo configurável, iluminação e pedestal em relevo. */
public final class CharacterAvatarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path path = new Path();
    private final IsometricAnimation animation = new IsometricAnimation();
    private Appearance appearance = Appearance.defaultAppearance();

    public CharacterAvatarView(Context context) {
        super(context);
        setBackground(UiKit.tintedBackground(
                context,
                UiKit.surfaceAltColor(context),
                UiKit.primaryDarkColor(context),
                14
        ));
        setContentDescription("Prévia isométrica 2.5D animada da aparência do personagem");
    }

    public void setAppearance(Appearance appearance) {
        this.appearance = Objects.requireNonNull(appearance, "A aparência é obrigatória.");
        setContentDescription(
                "Prévia isométrica 2.5D animada. Corpo " + appearance.getBodyType()
                        + ", pele " + appearance.getSkinTone()
                        + ", cabelo " + appearance.getHairStyle()
                        + ", cor " + appearance.getHairColor()
        );
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(
                resolveSize(UiKit.dp(getContext(), 220), widthMeasureSpec),
                resolveSize(UiKit.dp(getContext(), 250), heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() * 0.50f;
        float groundY = getHeight() * 0.875f;
        float size = getHeight();
        drawAtmosphere(canvas, centerX, groundY, size);
        drawPedestal(canvas, centerX, groundY, size);
        paint.setColor(Color.argb(115, 0, 0, 0));
        canvas.drawOval(new RectF(
                centerX - size * 0.20f, groundY - size * 0.028f,
                centerX + size * 0.20f, groundY + size * 0.045f
        ), paint);
        IsometricCharacterRenderer.draw(
                getContext(), canvas, paint, appearance,
                centerX, groundY + size * 0.012f, size * 0.85f,
                animation.sample(SystemClock.uptimeMillis(), UiKit.isReducedMotion(getContext()))
        );
        if (!UiKit.isReducedMotion(getContext())) postInvalidateOnAnimation();
    }

    private void drawAtmosphere(Canvas canvas, float centerX, float groundY, float size) {
        paint.setShader(new RadialGradient(
                centerX - size * 0.07f, groundY - size * 0.54f, size * 0.46f,
                new int[]{Color.argb(115, 229, 172, 83), Color.argb(28, 111, 120, 110),
                        Color.TRANSPARENT},
                new float[]{0f, 0.57f, 1f}, Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(centerX, groundY - size * 0.45f, size * 0.53f, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, size * 0.005f));
        paint.setColor(Color.argb(82, 225, 192, 126));
        canvas.drawOval(new RectF(
                centerX - size * 0.30f, groundY - size * 0.73f,
                centerX + size * 0.30f, groundY - size * 0.13f
        ), paint);
        paint.setColor(Color.argb(45, 215, 179, 104));
        canvas.drawOval(new RectF(
                centerX - size * 0.265f, groundY - size * 0.695f,
                centerX + size * 0.265f, groundY - size * 0.165f
        ), paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawPedestal(Canvas canvas, float centerX, float groundY, float size) {
        float width = size * 0.37f;
        float rise = size * 0.075f;
        float thickness = size * 0.046f;
        path.reset();
        path.moveTo(centerX - width, groundY);
        path.lineTo(centerX, groundY + rise);
        path.lineTo(centerX, groundY + rise + thickness);
        path.lineTo(centerX - width, groundY + thickness);
        path.close();
        paint.setColor(Color.rgb(52, 45, 38));
        canvas.drawPath(path, paint);
        path.reset();
        path.moveTo(centerX, groundY + rise);
        path.lineTo(centerX + width, groundY);
        path.lineTo(centerX + width, groundY + thickness);
        path.lineTo(centerX, groundY + rise + thickness);
        path.close();
        paint.setColor(Color.rgb(36, 33, 31));
        canvas.drawPath(path, paint);
        path.reset();
        path.moveTo(centerX, groundY - rise);
        path.lineTo(centerX + width, groundY);
        path.lineTo(centerX, groundY + rise);
        path.lineTo(centerX - width, groundY);
        path.close();
        paint.setShader(new LinearGradient(
                centerX - width, groundY - rise, centerX + width, groundY + rise,
                Color.rgb(108, 91, 69), Color.rgb(60, 56, 48), Shader.TileMode.CLAMP
        ));
        canvas.drawPath(path, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, size * 0.005f));
        paint.setColor(Color.argb(182, 202, 163, 95));
        canvas.drawPath(path, paint);
        canvas.drawOval(new RectF(
                centerX - width * 0.69f, groundY - rise * 0.50f,
                centerX + width * 0.69f, groundY + rise * 0.50f
        ), paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
