package com.yandelaroli.rpgsolo.core.media;

/** Estado temporal Java puro para caminhada, repouso, ataque, impacto e colisão. */
public final class IsometricAnimation {
    public enum Action {
        IDLE(0L), WALK(340L), ATTACK(380L), HURT(300L), BLOCKED(230L);

        private final long durationMillis;

        Action(long durationMillis) { this.durationMillis = durationMillis; }
        public long getDurationMillis() { return durationMillis; }
    }

    public enum Facing {
        NORTH(0, -1, false), EAST(1, 0, false), SOUTH(0, 1, true), WEST(-1, 0, true);

        private final int deltaX;
        private final int deltaY;
        private final boolean mirrored;

        Facing(int deltaX, int deltaY, boolean mirrored) {
            this.deltaX = deltaX;
            this.deltaY = deltaY;
            this.mirrored = mirrored;
        }

        public int getDeltaX() { return deltaX; }
        public int getDeltaY() { return deltaY; }
        public boolean isMirrored() { return mirrored; }

        public static Facing fromStep(int deltaX, int deltaY) {
            for (Facing facing : values()) {
                if (facing.deltaX == deltaX && facing.deltaY == deltaY) return facing;
            }
            throw new IllegalArgumentException("A direção precisa ser um passo cardinal.");
        }
    }

    private Action action = Action.IDLE;
    private Facing facing = Facing.EAST;
    private long startedAtMillis;

    public void walk(int deltaX, int deltaY, long nowMillis) {
        facing = Facing.fromStep(deltaX, deltaY);
        begin(Action.WALK, nowMillis);
    }

    public void attack(long nowMillis) { begin(Action.ATTACK, nowMillis); }
    public void hurt(long nowMillis) { begin(Action.HURT, nowMillis); }

    public void block(int deltaX, int deltaY, long nowMillis) {
        facing = Facing.fromStep(deltaX, deltaY);
        begin(Action.BLOCKED, nowMillis);
    }

    public Action actionAt(long nowMillis) {
        return action != Action.IDLE && elapsed(nowMillis) >= action.getDurationMillis()
                ? Action.IDLE : action;
    }

    public boolean isActive(long nowMillis) {
        return actionAt(nowMillis) != Action.IDLE;
    }

    public Facing getFacing() { return facing; }

    public Pose sample(long nowMillis, boolean reducedMotion) {
        Action current = actionAt(nowMillis);
        if (reducedMotion) return Pose.still(facing);
        if (current == Action.IDLE) {
            float breath = (float) Math.sin(nowMillis / 520.0);
            return new Pose(Action.IDLE, facing, 1f, 0f,
                    -Math.max(0f, breath) * 0.010f,
                    1f + breath * 0.006f, 1f - breath * 0.006f,
                    breath * 0.50f, 0f);
        }

        float progress = Math.min(1f, elapsed(nowMillis) / (float) current.getDurationMillis());
        float arc = (float) Math.sin(Math.PI * progress);
        float swing = (float) Math.sin(Math.PI * progress * 4f);
        switch (current) {
            case WALK:
                return new Pose(current, facing, smooth(progress), swing * 0.013f,
                        -Math.abs(swing) * 0.037f,
                        1f + Math.abs(swing) * 0.022f,
                        1f - Math.abs(swing) * 0.018f,
                        swing * 2.2f, 0f);
            case ATTACK:
                return new Pose(current, facing, 1f,
                        (facing.isMirrored() ? -1f : 1f) * arc * 0.090f,
                        -arc * 0.020f, 1f + arc * 0.055f,
                        1f - arc * 0.030f,
                        (facing.isMirrored() ? 1f : -1f) * arc * 11f,
                        arc * 0.22f);
            case HURT:
                return new Pose(current, facing, 1f,
                        (float) Math.sin(progress * Math.PI * 6f) * arc * 0.045f,
                        0f, 1f - arc * 0.035f, 1f,
                        arc * 4f, arc * 0.68f);
            case BLOCKED:
                return new Pose(current, facing, 1f,
                        (facing.isMirrored() ? 1f : -1f) * arc * 0.035f,
                        0f, 1f - arc * 0.045f, 1f + arc * 0.030f,
                        0f, arc * 0.35f);
            default:
                return Pose.still(facing);
        }
    }

    private void begin(Action next, long nowMillis) {
        if (nowMillis < 0L) throw new IllegalArgumentException("O instante não pode ser negativo.");
        action = next;
        startedAtMillis = nowMillis;
    }

    private long elapsed(long nowMillis) {
        return Math.max(0L, nowMillis - startedAtMillis);
    }

    private static float smooth(float value) {
        return value * value * (3f - 2f * value);
    }

    public static final class Pose {
        private final Action action;
        private final Facing facing;
        private final float travelProgress;
        private final float horizontalOffset;
        private final float verticalOffset;
        private final float widthScale;
        private final float heightScale;
        private final float rotationDegrees;
        private final float impactStrength;

        private Pose(
                Action action, Facing facing, float travelProgress,
                float horizontalOffset, float verticalOffset,
                float widthScale, float heightScale,
                float rotationDegrees, float impactStrength
        ) {
            this.action = action;
            this.facing = facing;
            this.travelProgress = travelProgress;
            this.horizontalOffset = horizontalOffset;
            this.verticalOffset = verticalOffset;
            this.widthScale = widthScale;
            this.heightScale = heightScale;
            this.rotationDegrees = rotationDegrees;
            this.impactStrength = impactStrength;
        }

        public static Pose still(Facing facing) {
            return new Pose(Action.IDLE, facing, 1f, 0f, 0f, 1f, 1f, 0f, 0f);
        }

        public Action getAction() { return action; }
        public Facing getFacing() { return facing; }
        public float getTravelProgress() { return travelProgress; }
        public float getHorizontalOffset() { return horizontalOffset; }
        public float getVerticalOffset() { return verticalOffset; }
        public float getWidthScale() { return widthScale; }
        public float getHeightScale() { return heightScale; }
        public float getRotationDegrees() { return rotationDegrees; }
        public float getImpactStrength() { return impactStrength; }
    }
}
