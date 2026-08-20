package com.yandelaroli.rpgsolo.core.media;

import java.util.Optional;

/**
 * Conversão Java pura entre grade lógica e losangos de uma câmera isométrica 2:1.
 * A projeção não conhece combate, exploração nem Android.
 */
public final class IsometricProjection {
    private static final float HEIGHT_RATIO = 0.5f;

    private final int columns;
    private final int rows;
    private final float tileWidth;
    private final float tileHeight;
    private final float originX;
    private final float originY;

    public IsometricProjection(
            int columns,
            int rows,
            float tileWidth,
            float originX,
            float originY
    ) {
        if (columns <= 0 || rows <= 0) {
            throw new IllegalArgumentException("A grade isométrica precisa de linhas e colunas.");
        }
        if (!Float.isFinite(tileWidth) || tileWidth <= 0f) {
            throw new IllegalArgumentException("A largura do losango precisa ser positiva.");
        }
        if (!Float.isFinite(originX) || !Float.isFinite(originY)) {
            throw new IllegalArgumentException("A origem isométrica precisa ser finita.");
        }
        this.columns = columns;
        this.rows = rows;
        this.tileWidth = tileWidth;
        this.tileHeight = tileWidth * HEIGHT_RATIO;
        this.originX = originX;
        this.originY = originY;
    }

    public static IsometricProjection fit(
            int columns,
            int rows,
            float availableWidth,
            float availableHeight,
            float topInset
    ) {
        if (!Float.isFinite(availableWidth) || !Float.isFinite(availableHeight)
                || availableWidth <= 0f || availableHeight <= 0f) {
            throw new IllegalArgumentException("A área disponível precisa ser positiva.");
        }
        float usableHeight = Math.max(1f, availableHeight - Math.max(0f, topInset));
        float span = columns + rows;
        float widthLimited = availableWidth * 2f / span;
        float heightLimited = usableHeight * 4f / span;
        float tileWidth = Math.min(widthLimited, heightLimited);
        float leftInset = (availableWidth - span * tileWidth * 0.5f) * 0.5f;
        float originX = leftInset + rows * tileWidth * 0.5f;
        float originY = Math.max(0f, topInset) + tileWidth * HEIGHT_RATIO * 0.5f;
        return new IsometricProjection(columns, rows, tileWidth, originX, originY);
    }

    public float centerX(int column, int row) {
        requireCell(column, row);
        return originX + (column - row) * tileWidth * 0.5f;
    }

    public float centerY(int column, int row) {
        requireCell(column, row);
        return originY + (column + row) * tileHeight * 0.5f;
    }

    public Optional<IsometricCell> cellAt(float screenX, float screenY) {
        if (!Float.isFinite(screenX) || !Float.isFinite(screenY)) return Optional.empty();
        float normalizedX = (screenX - originX) / (tileWidth * 0.5f);
        float normalizedY = (screenY - originY) / (tileHeight * 0.5f);
        int column = Math.round((normalizedY + normalizedX) * 0.5f);
        int row = Math.round((normalizedY - normalizedX) * 0.5f);
        if (!contains(column, row)) return Optional.empty();

        float distanceX = Math.abs(screenX - centerX(column, row)) / (tileWidth * 0.5f);
        float distanceY = Math.abs(screenY - centerY(column, row)) / (tileHeight * 0.5f);
        if (distanceX + distanceY > 1.001f) return Optional.empty();
        return Optional.of(new IsometricCell(column, row));
    }

    public boolean contains(int column, int row) {
        return column >= 0 && column < columns && row >= 0 && row < rows;
    }

    public int getColumns() { return columns; }
    public int getRows() { return rows; }
    public float getTileWidth() { return tileWidth; }
    public float getTileHeight() { return tileHeight; }
    public float getOriginX() { return originX; }
    public float getOriginY() { return originY; }

    private void requireCell(int column, int row) {
        if (!contains(column, row)) {
            throw new IllegalArgumentException("Célula fora da grade: " + column + "," + row);
        }
    }
}
