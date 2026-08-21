package com.yandelaroli.rpgsolo.core.media;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class IsometricAnimationTest {
    @Test
    public void startsIdleFacingSoutheast() {
        IsometricAnimation animation = new IsometricAnimation();
        assertEquals(IsometricAnimation.Action.IDLE, animation.actionAt(0L));
        assertEquals(IsometricAnimation.Facing.EAST, animation.getFacing());
    }

    @Test
    public void fourDirectionsPreserveCardinalOrientation() {
        assertEquals(IsometricAnimation.Facing.NORTH, IsometricAnimation.Facing.fromStep(0, -1));
        assertEquals(IsometricAnimation.Facing.EAST, IsometricAnimation.Facing.fromStep(1, 0));
        assertEquals(IsometricAnimation.Facing.SOUTH, IsometricAnimation.Facing.fromStep(0, 1));
        assertEquals(IsometricAnimation.Facing.WEST, IsometricAnimation.Facing.fromStep(-1, 0));
    }

    @Test
    public void directionsToLeftMirrorTheIsometricSprite() {
        assertFalse(IsometricAnimation.Facing.EAST.isMirrored());
        assertFalse(IsometricAnimation.Facing.NORTH.isMirrored());
        assertTrue(IsometricAnimation.Facing.SOUTH.isMirrored());
        assertTrue(IsometricAnimation.Facing.WEST.isMirrored());
    }

    @Test
    public void walkBeginsAtPreviousCellAndFinishesAtDestination() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.walk(1, 0, 100L);
        assertEquals(IsometricAnimation.Action.WALK, animation.actionAt(100L));
        assertEquals(0f, animation.sample(100L, false).getTravelProgress(), 0.001f);
        assertTrue(animation.sample(270L, false).getTravelProgress() > 0.45f);
        assertEquals(IsometricAnimation.Action.IDLE, animation.actionAt(440L));
    }

    @Test
    public void walkProducesVisibleBobAndBodyRotation() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.walk(0, 1, 0L);
        IsometricAnimation.Pose pose = animation.sample(42L, false);
        assertTrue(pose.getVerticalOffset() < 0f);
        assertTrue(Math.abs(pose.getRotationDegrees()) > 0.1f);
        assertEquals(IsometricAnimation.Facing.SOUTH, pose.getFacing());
    }

    @Test
    public void attackLungesAndReturnsToIdle() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.attack(500L);
        IsometricAnimation.Pose pose = animation.sample(690L, false);
        assertEquals(IsometricAnimation.Action.ATTACK, pose.getAction());
        assertTrue(pose.getHorizontalOffset() > 0.05f);
        assertEquals(IsometricAnimation.Action.IDLE, animation.actionAt(880L));
    }

    @Test
    public void damageFlashesAndRecoils() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.hurt(200L);
        IsometricAnimation.Pose pose = animation.sample(350L, false);
        assertEquals(IsometricAnimation.Action.HURT, pose.getAction());
        assertTrue(pose.getImpactStrength() > 0.60f);
        assertEquals(IsometricAnimation.Action.IDLE, animation.actionAt(500L));
    }

    @Test
    public void collisionFacesObstacleAndRebounds() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.block(-1, 0, 100L);
        IsometricAnimation.Pose pose = animation.sample(215L, false);
        assertEquals(IsometricAnimation.Action.BLOCKED, pose.getAction());
        assertEquals(IsometricAnimation.Facing.WEST, pose.getFacing());
        assertTrue(pose.getHorizontalOffset() > 0f);
    }

    @Test
    public void reducedMotionDisablesTransformsAndInterpolation() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.walk(0, 1, 100L);
        IsometricAnimation.Pose pose = animation.sample(180L, true);
        assertEquals(1f, pose.getTravelProgress(), 0.001f);
        assertEquals(0f, pose.getVerticalOffset(), 0.001f);
        assertEquals(0f, pose.getRotationDegrees(), 0.001f);
        assertEquals(IsometricAnimation.Facing.SOUTH, pose.getFacing());
    }

    @Test
    public void newActionReplacesPreviousAnimation() {
        IsometricAnimation animation = new IsometricAnimation();
        animation.walk(1, 0, 100L);
        animation.hurt(150L);
        assertEquals(IsometricAnimation.Action.HURT, animation.actionAt(160L));
    }

    @Test
    public void idleBreathesWithoutTranslatingAcrossCells() {
        IsometricAnimation.Pose pose = new IsometricAnimation().sample(817L, false);
        assertEquals(IsometricAnimation.Action.IDLE, pose.getAction());
        assertEquals(1f, pose.getTravelProgress(), 0.001f);
        assertTrue(pose.getHeightScale() > 0.98f);
    }

    @Test
    public void invalidDirectionAndNegativeTimeAreRejected() {
        IsometricAnimation animation = new IsometricAnimation();
        assertThrows(IllegalArgumentException.class,
                () -> IsometricAnimation.Facing.fromStep(1, 1));
        assertThrows(IllegalArgumentException.class, () -> animation.walk(1, 0, -1L));
    }
}
