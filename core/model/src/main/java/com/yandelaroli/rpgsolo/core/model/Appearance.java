package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class Appearance {
    public enum BodyType {
        LIGHT("Leve"), BALANCED("Equilibrado"), ROBUST("Robusto");
        private final String label;
        BodyType(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum SkinTone {
        DEEP("Escura", "#5A3526"), BROWN("Marrom", "#8C5A3C"), TAN("Bronzeada", "#C6865A"), LIGHT("Clara", "#E7B98A");
        private final String label;
        private final String colorHex;
        SkinTone(String label, String colorHex) { this.label = label; this.colorHex = colorHex; }
        public String getColorHex() { return colorHex; }
        @Override public String toString() { return label; }
    }

    public enum HairStyle {
        SHORT("Curto"), LONG("Longo"), BRAIDED("Trançado"), SHAVED("Raspado");
        private final String label;
        HairStyle(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum HairColor {
        BLACK("Preto", "#241C1A"), BROWN("Castanho", "#5A3825"), BLOND("Loiro", "#D6B45F"), RED("Ruivo", "#9E442B"), SILVER("Prateado", "#B8BEC7");
        private final String label;
        private final String colorHex;
        HairColor(String label, String colorHex) { this.label = label; this.colorHex = colorHex; }
        public String getColorHex() { return colorHex; }
        @Override public String toString() { return label; }
    }

    private final BodyType bodyType;
    private final SkinTone skinTone;
    private final HairStyle hairStyle;
    private final HairColor hairColor;

    public Appearance(BodyType bodyType, SkinTone skinTone, HairStyle hairStyle, HairColor hairColor) {
        this.bodyType = Objects.requireNonNull(bodyType);
        this.skinTone = Objects.requireNonNull(skinTone);
        this.hairStyle = Objects.requireNonNull(hairStyle);
        this.hairColor = Objects.requireNonNull(hairColor);
    }

    public static Appearance defaultAppearance() {
        return new Appearance(BodyType.BALANCED, SkinTone.BROWN, HairStyle.SHORT, HairColor.BLACK);
    }

    public BodyType getBodyType() { return bodyType; }
    public SkinTone getSkinTone() { return skinTone; }
    public HairStyle getHairStyle() { return hairStyle; }
    public HairColor getHairColor() { return hairColor; }
}
