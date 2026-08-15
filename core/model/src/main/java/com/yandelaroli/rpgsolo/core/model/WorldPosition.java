package com.yandelaroli.rpgsolo.core.model;

public final class WorldPosition {
    private final int x;
    private final int y;

    public WorldPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public WorldPosition move(int deltaX, int deltaY, int maxX, int maxY) {
        int nextX = Math.max(0, Math.min(maxX, x + deltaX));
        int nextY = Math.max(0, Math.min(maxY, y + deltaY));
        return new WorldPosition(nextX, nextY);
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof WorldPosition)) return false;
        WorldPosition that = (WorldPosition) other;
        return x == that.x && y == that.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }
}
