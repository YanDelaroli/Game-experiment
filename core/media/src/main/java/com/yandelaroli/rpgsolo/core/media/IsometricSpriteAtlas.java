package com.yandelaroli.rpgsolo.core.media;

import com.yandelaroli.rpgsolo.core.model.Appearance;

import java.util.Objects;

/** Coordenadas determinísticas dos atlas transparentes incluídos no APK. */
public final class IsometricSpriteAtlas {
    public enum Foliage { OAK, PINE, WILLOW, ROCKS }
    public enum Landmark { CITY, DUNGEON, RUIN, POINT_OF_INTEREST }
    public enum Terrain { ROAD, GRASSLAND, FOREST, HILLS, SWAMP, WATER }

    private IsometricSpriteAtlas() {}

    public static Tile adventurer(Appearance appearance) {
        Objects.requireNonNull(appearance, "A aparência é obrigatória.");
        return new Tile(
                appearance.getBodyType().ordinal(), appearance.getSkinTone().ordinal(),
                Appearance.BodyType.values().length, Appearance.SkinTone.values().length
        );
    }

    public static Tile foliage(Foliage foliage) {
        int index = Objects.requireNonNull(foliage, "A vegetação é obrigatória.").ordinal();
        return new Tile(index % 2, index / 2, 2, 2);
    }

    public static Tile landmark(Landmark landmark) {
        int index = Objects.requireNonNull(landmark, "O marco é obrigatório.").ordinal();
        return new Tile(index % 2, index / 2, 2, 2);
    }

    public static Tile terrain(Terrain terrain) {
        int index = Objects.requireNonNull(terrain, "O terreno é obrigatório.").ordinal();
        return new Tile(index % 3, index / 3, 3, 2);
    }

    public static final class Tile {
        private final int column;
        private final int row;
        private final int columns;
        private final int rows;

        private Tile(int column, int row, int columns, int rows) {
            this.column = column;
            this.row = row;
            this.columns = columns;
            this.rows = rows;
        }

        public int getColumn() { return column; }
        public int getRow() { return row; }
        public int getColumns() { return columns; }
        public int getRows() { return rows; }
        public int left(int atlasWidth) { return boundary(atlasWidth, column, columns); }
        public int right(int atlasWidth) { return boundary(atlasWidth, column + 1, columns); }
        public int top(int atlasHeight) { return boundary(atlasHeight, row, rows); }
        public int bottom(int atlasHeight) { return boundary(atlasHeight, row + 1, rows); }

        private int boundary(int size, int index, int divisions) {
            if (size < divisions) {
                throw new IllegalArgumentException("O atlas é menor do que sua grade.");
            }
            return (int) (((long) size * index) / divisions);
        }
    }
}
