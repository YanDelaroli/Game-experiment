package com.yandelaroli.rpgsolo.core.media;

import com.yandelaroli.rpgsolo.core.model.Appearance;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class IsometricCharacterAnchorsTest {
    @Test
    public void lightBodyUsesItsOwnRightShiftedScalp() {
        IsometricCharacterAnchors.Head head = head(Appearance.BodyType.LIGHT,
                Appearance.SkinTone.BROWN);
        assertEquals(0.528f, head.getCenterXFraction(), 0.001f);
        assertEquals(0.044f, head.getRadiusFraction(), 0.001f);
    }

    @Test
    public void balancedBodyKeepsCenteredScalp() {
        IsometricCharacterAnchors.Head head = head(Appearance.BodyType.BALANCED,
                Appearance.SkinTone.BROWN);
        assertEquals(0.505f, head.getCenterXFraction(), 0.001f);
        assertEquals(0.048f, head.getRadiusFraction(), 0.001f);
    }

    @Test
    public void robustBodyMovesHairLeftAndExpandsItsVolume() {
        IsometricCharacterAnchors.Head light = head(Appearance.BodyType.LIGHT,
                Appearance.SkinTone.TAN);
        IsometricCharacterAnchors.Head robust = head(Appearance.BodyType.ROBUST,
                Appearance.SkinTone.TAN);
        assertTrue(robust.getCenterXFraction() < light.getCenterXFraction());
        assertTrue(robust.getRadiusFraction() > light.getRadiusFraction());
    }

    @Test
    public void firstAtlasRowReceivesItsActualVerticalOffset() {
        IsometricCharacterAnchors.Head deep = head(Appearance.BodyType.BALANCED,
                Appearance.SkinTone.DEEP);
        IsometricCharacterAnchors.Head tan = head(Appearance.BodyType.BALANCED,
                Appearance.SkinTone.TAN);
        assertTrue(deep.getCrownYFraction() > tan.getCrownYFraction());
    }

    @Test
    public void everyBodyAndSkinAnchorStaysInsideItsSprite() {
        for (Appearance.BodyType body : Appearance.BodyType.values()) {
            for (Appearance.SkinTone skin : Appearance.SkinTone.values()) {
                IsometricCharacterAnchors.Head anchor = head(body, skin);
                assertTrue(anchor.getCenterXFraction() > 0.45f);
                assertTrue(anchor.getCenterXFraction() < 0.56f);
                assertTrue(anchor.getCrownYFraction() > 0f);
                assertTrue(anchor.getCrownYFraction() < 0.09f);
                assertTrue(anchor.getRadiusFraction() > 0.035f);
            }
        }
    }

    @Test
    public void hairstyleAndColorDoNotMoveThePhysicalSkull() {
        Appearance shortHair = new Appearance(Appearance.BodyType.ROBUST,
                Appearance.SkinTone.LIGHT, Appearance.HairStyle.SHORT,
                Appearance.HairColor.BLACK);
        Appearance longHair = new Appearance(Appearance.BodyType.ROBUST,
                Appearance.SkinTone.LIGHT, Appearance.HairStyle.LONG,
                Appearance.HairColor.SILVER);
        assertEquals(IsometricCharacterAnchors.head(shortHair).getCenterXFraction(),
                IsometricCharacterAnchors.head(longHair).getCenterXFraction(), 0.001f);
    }

    @Test
    public void missingAppearanceIsRejected() {
        assertThrows(NullPointerException.class, () -> IsometricCharacterAnchors.head(null));
    }

    private static IsometricCharacterAnchors.Head head(
            Appearance.BodyType body, Appearance.SkinTone skin
    ) {
        return IsometricCharacterAnchors.head(new Appearance(body, skin,
                Appearance.HairStyle.BRAIDED, Appearance.HairColor.BROWN));
    }
}
