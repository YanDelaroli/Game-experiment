package com.yandelaroli.rpgsolo.core.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

import com.yandelaroli.rpgsolo.core.model.Appearance;

import java.util.Objects;

/** Compõe corpo, tom de pele e cabelo sobre a mesma silhueta isométrica 2.5D. */
public final class IsometricCharacterRenderer {
    private IsometricCharacterRenderer() {}

    public static RectF draw(
            Context context, Canvas canvas, Paint paint, Appearance appearance,
            float centerX, float groundY, float height
    ) {
        return draw(
                context, canvas, paint, appearance, centerX, groundY, height,
                IsometricAnimation.Pose.still(IsometricAnimation.Facing.EAST)
        );
    }

    public static RectF draw(
            Context context, Canvas canvas, Paint paint, Appearance appearance,
            float centerX, float groundY, float height, IsometricAnimation.Pose pose
    ) {
        Objects.requireNonNull(context, "O contexto é obrigatório.");
        Objects.requireNonNull(canvas, "A tela é obrigatória.");
        Objects.requireNonNull(paint, "O pincel é obrigatório.");
        Objects.requireNonNull(appearance, "A aparência é obrigatória.");
        Objects.requireNonNull(pose, "A pose da animação é obrigatória.");

        int savedCanvas = canvas.save();
        canvas.translate(height * pose.getHorizontalOffset(), height * pose.getVerticalOffset());
        canvas.rotate(pose.getRotationDegrees(), centerX, groundY);
        canvas.scale(
                (pose.getFacing().isMirrored() ? -1f : 1f) * pose.getWidthScale(),
                pose.getHeightScale(), centerX, groundY
        );

        Bitmap atlas = FantasyArt.sprite(context, FantasyArt.Sprite.ADVENTURER_APPEARANCES);
        if (atlas == null || height <= 0f) {
            RectF fallback = drawFallback(context, canvas, paint, centerX, groundY, height);
            canvas.restoreToCount(savedCanvas);
            return fallback;
        }

        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.adventurer(appearance);
        Rect source = new Rect(
                tile.left(atlas.getWidth()), tile.top(atlas.getHeight()),
                tile.right(atlas.getWidth()), tile.bottom(atlas.getHeight())
        );
        float width = height * source.width() / source.height();
        RectF destination = new RectF(
                centerX - width * 0.5f, groundY - height,
                centerX + width * 0.5f, groundY
        );
        paint.setShader(null);
        paint.setAlpha(255);
        if (pose.getImpactStrength() > 0f) {
            int tint = pose.getAction() == IsometricAnimation.Action.ATTACK
                    ? Color.rgb(244, 190, 87) : Color.rgb(217, 76, 72);
            paint.setColorFilter(new PorterDuffColorFilter(
                    Color.argb(
                            Math.round(190f * pose.getImpactStrength()),
                            Color.red(tint), Color.green(tint), Color.blue(tint)
                    ), PorterDuff.Mode.SRC_ATOP
            ));
        }
        canvas.drawBitmap(atlas, source, destination, paint);
        paint.setColorFilter(null);
        drawHair(canvas, paint, appearance, destination);
        canvas.restoreToCount(savedCanvas);
        return destination;
    }

    private static RectF drawFallback(
            Context context, Canvas canvas, Paint paint,
            float centerX, float groundY, float height
    ) {
        Bitmap sprite = FantasyArt.sprite(context, FantasyArt.Sprite.ADVENTURER);
        float safeHeight = Math.max(1f, height);
        float width = sprite == null ? safeHeight * 0.72f
                : safeHeight * sprite.getWidth() / sprite.getHeight();
        RectF destination = new RectF(
                centerX - width * 0.5f, groundY - safeHeight,
                centerX + width * 0.5f, groundY
        );
        if (sprite != null) canvas.drawBitmap(sprite, null, destination, paint);
        return destination;
    }

    private static void drawHair(
            Canvas canvas, Paint paint, Appearance appearance, RectF destination
    ) {
        if (appearance.getHairStyle() == Appearance.HairStyle.SHAVED) return;

        float scale = destination.height();
        IsometricCharacterAnchors.Head head = IsometricCharacterAnchors.head(appearance);
        float centerX = destination.left + destination.width() * head.getCenterXFraction();
        float crownY = destination.top + scale * head.getCrownYFraction();
        float radius = scale * head.getRadiusFraction();
        int base = Color.parseColor(appearance.getHairColor().getColorHex());
        int shade = mix(base, Color.BLACK, 0.38f);
        int highlight = mix(base, Color.rgb(255, 225, 171), 0.34f);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(
                centerX - radius, crownY - radius,
                centerX + radius, crownY + radius * 1.8f,
                new int[]{highlight, base, shade}, null, Shader.TileMode.CLAMP
        ));

        Path crown = new Path();
        crown.moveTo(centerX - radius * 1.08f, crownY + radius * 0.20f);
        crown.cubicTo(
                centerX - radius * 1.05f, crownY - radius * 0.90f,
                centerX - radius * 0.30f, crownY - radius * 1.10f,
                centerX + radius * 0.10f, crownY - radius * 0.94f
        );
        crown.cubicTo(
                centerX + radius * 1.05f, crownY - radius * 0.85f,
                centerX + radius * 1.07f, crownY - radius * 0.12f,
                centerX + radius * 0.96f, crownY + radius * 0.35f
        );
        crown.lineTo(centerX + radius * 0.49f, crownY + radius * 0.15f);
        crown.lineTo(centerX + radius * 0.22f, crownY + radius * 0.40f);
        crown.lineTo(centerX - radius * 0.12f, crownY + radius * 0.05f);
        crown.close();
        canvas.drawPath(crown, paint);

        switch (appearance.getHairStyle()) {
            case LONG:
                drawLongHair(canvas, paint, centerX, crownY, radius);
                break;
            case BRAIDED:
                drawBraid(canvas, paint, centerX, crownY, radius, base, highlight);
                break;
            case SHORT:
            default:
                canvas.drawOval(new RectF(
                        centerX - radius * 0.70f, crownY - radius * 0.52f,
                        centerX + radius * 0.15f, crownY - radius * 0.24f
                ), paint);
                break;
        }
        paint.setShader(null);
        paint.setAlpha(255);
    }

    private static void drawLongHair(
            Canvas canvas, Paint paint, float centerX, float crownY, float radius
    ) {
        Path leftLock = new Path();
        leftLock.moveTo(centerX - radius * 0.94f, crownY - radius * 0.08f);
        leftLock.cubicTo(
                centerX - radius * 1.48f, crownY + radius * 0.85f,
                centerX - radius * 1.34f, crownY + radius * 2.13f,
                centerX - radius * 0.89f, crownY + radius * 2.80f
        );
        leftLock.lineTo(centerX - radius * 0.35f, crownY + radius * 1.80f);
        leftLock.lineTo(centerX - radius * 0.55f, crownY + radius * 0.40f);
        leftLock.close();
        canvas.drawPath(leftLock, paint);

        Path rightLock = new Path();
        rightLock.moveTo(centerX + radius * 0.72f, crownY + radius * 0.04f);
        rightLock.cubicTo(
                centerX + radius * 1.17f, crownY + radius * 0.72f,
                centerX + radius * 1.36f, crownY + radius * 1.80f,
                centerX + radius * 0.75f, crownY + radius * 2.18f
        );
        rightLock.lineTo(centerX + radius * 0.46f, crownY + radius * 0.68f);
        rightLock.close();
        canvas.drawPath(rightLock, paint);
    }

    private static void drawBraid(
            Canvas canvas, Paint paint, float centerX, float crownY, float radius,
            int base, int highlight
    ) {
        float braidX = centerX + radius * 0.84f;
        for (int index = 0; index < 5; index++) {
            float braidY = crownY + radius * (0.45f + index * 0.44f);
            float braidRadius = radius * (0.39f - index * 0.035f);
            paint.setShader(null);
            paint.setColor(index % 2 == 0 ? base : highlight);
            canvas.drawOval(new RectF(
                    braidX - braidRadius, braidY - braidRadius * 0.64f,
                    braidX + braidRadius, braidY + braidRadius * 0.64f
            ), paint);
            braidX += radius * 0.06f;
        }
    }

    private static int mix(int base, int target, float amount) {
        float remain = 1f - amount;
        return Color.rgb(
                Math.round(Color.red(base) * remain + Color.red(target) * amount),
                Math.round(Color.green(base) * remain + Color.green(target) * amount),
                Math.round(Color.blue(base) * remain + Color.blue(target) * amount)
        );
    }
}
