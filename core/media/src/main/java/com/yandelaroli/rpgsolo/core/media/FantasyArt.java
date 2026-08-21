package com.yandelaroli.rpgsolo.core.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;

import java.util.Objects;

/** Catálogo único dos recursos visuais originais e dos atlas isométricos offline. */
public final class FantasyArt {
    public enum Sprite {
        ADVENTURER(R.drawable.sprite_adventurer),
        RAIDER(R.drawable.sprite_raider),
        MIREFANG(R.drawable.sprite_mirefang),
        ADVENTURER_APPEARANCES(R.drawable.atlas_adventurers),
        FOLIAGE(R.drawable.atlas_foliage),
        LANDMARKS(R.drawable.atlas_landmarks),
        TERRAIN_MATERIALS(R.drawable.atlas_terrain_materials),
        CAMPFIRE(R.drawable.sprite_campfire);

        private final int resourceId;

        Sprite(int resourceId) {
            this.resourceId = resourceId;
        }

        public int getResourceId() { return resourceId; }
    }

    private static final LruCache<Integer, Bitmap> BITMAPS = new LruCache<>(12);

    private FantasyArt() {}

    public static Bitmap sprite(Context context, Sprite sprite) {
        Objects.requireNonNull(context, "O contexto é obrigatório.");
        Objects.requireNonNull(sprite, "O sprite é obrigatório.");
        Bitmap cached = BITMAPS.get(sprite.getResourceId());
        if (cached != null && !cached.isRecycled()) return cached;
        Bitmap decoded = BitmapFactory.decodeResource(
                context.getApplicationContext().getResources(),
                sprite.getResourceId()
        );
        if (decoded != null) BITMAPS.put(sprite.getResourceId(), decoded);
        return decoded;
    }

    public static int campaignHeaderResource() {
        return R.drawable.campaign_veil_of_ashes;
    }

    public static int companionsAtlasResource() {
        return R.drawable.companions_atlas;
    }

    public static boolean verifyPack(Context context) {
        if (context == null) return false;
        for (Sprite sprite : Sprite.values()) {
            Bitmap bitmap = sprite(context, sprite);
            if (bitmap == null || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) return false;
        }
        Bitmap header = BitmapFactory.decodeResource(
                context.getResources(), campaignHeaderResource()
        );
        Bitmap companions = BitmapFactory.decodeResource(
                context.getResources(), companionsAtlasResource()
        );
        return header != null && companions != null;
    }
}
