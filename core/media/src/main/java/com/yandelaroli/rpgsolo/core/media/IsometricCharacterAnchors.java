package com.yandelaroli.rpgsolo.core.media;

import com.yandelaroli.rpgsolo.core.model.Appearance;

import java.util.Objects;

/** Âncoras calibradas nos crânios reais das doze figuras do atlas isométrico. */
public final class IsometricCharacterAnchors {
    private IsometricCharacterAnchors() {}

    public static Head head(Appearance appearance) {
        Objects.requireNonNull(appearance, "A aparência é obrigatória.");
        float centerX;
        float crownY;
        float radius;
        switch (appearance.getBodyType()) {
            case LIGHT:
                centerX = 0.528f;
                crownY = 0.040f;
                radius = 0.044f;
                break;
            case ROBUST:
                centerX = 0.491f;
                crownY = 0.034f;
                radius = 0.053f;
                break;
            case BALANCED:
            default:
                centerX = 0.505f;
                crownY = 0.037f;
                radius = 0.048f;
                break;
        }

        switch (appearance.getSkinTone()) {
            case DEEP:
                crownY += 0.021f;
                break;
            case BROWN:
                crownY += 0.008f;
                break;
            case TAN:
                crownY += 0.005f;
                break;
            case LIGHT:
            default:
                crownY += 0.007f;
                break;
        }
        return new Head(centerX, crownY, radius);
    }

    public static final class Head {
        private final float centerXFraction;
        private final float crownYFraction;
        private final float radiusFraction;

        private Head(float centerXFraction, float crownYFraction, float radiusFraction) {
            this.centerXFraction = centerXFraction;
            this.crownYFraction = crownYFraction;
            this.radiusFraction = radiusFraction;
        }

        public float getCenterXFraction() { return centerXFraction; }
        public float getCrownYFraction() { return crownYFraction; }
        public float getRadiusFraction() { return radiusFraction; }
    }
}
