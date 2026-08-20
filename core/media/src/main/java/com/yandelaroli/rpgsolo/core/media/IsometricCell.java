package com.yandelaroli.rpgsolo.core.media;

import java.util.Objects;

/** Célula lógica identificada a partir de uma projeção isométrica. */
public final class IsometricCell {
    private final int column;
    private final int row;

    public IsometricCell(int column, int row) {
        this.column = column;
        this.row = row;
    }

    public int getColumn() { return column; }
    public int getRow() { return row; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof IsometricCell)) return false;
        IsometricCell that = (IsometricCell) other;
        return column == that.column && row == that.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(column, row);
    }

    @Override
    public String toString() {
        return column + "," + row;
    }
}
