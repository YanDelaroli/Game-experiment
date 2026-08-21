package com.yandelaroli.rpgsolo.feature.exploration;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import com.yandelaroli.rpgsolo.core.exploration.ExplorationLocation;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationMap;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationTile;
import com.yandelaroli.rpgsolo.core.exploration.LocationType;
import com.yandelaroli.rpgsolo.core.exploration.TerrainType;
import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.IsometricAnimation;
import com.yandelaroli.rpgsolo.core.media.IsometricCell;
import com.yandelaroli.rpgsolo.core.media.IsometricCharacterRenderer;
import com.yandelaroli.rpgsolo.core.media.IsometricProjection;
import com.yandelaroli.rpgsolo.core.media.IsometricSpriteAtlas;
import com.yandelaroli.rpgsolo.core.media.IsometricTerrainVisuals;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class ExplorationMapView extends View {
    public interface CellListener {
        void onCellSelected(WorldPosition position);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path diamond = new Path();
    private final Path side = new Path();
    private final IsometricAnimation animation = new IsometricAnimation();
    private final ExplorationMap map;
    private final Appearance appearance;
    private final CellListener listener;
    private ExplorationProgress progress;
    private WorldPosition selectedPosition;
    private IsometricProjection projection;

    public ExplorationMapView(
            Context context,
            ExplorationMap map,
            ExplorationProgress progress,
            Appearance appearance,
            CellListener listener
    ) {
        super(context);
        this.map = map;
        this.progress = progress;
        this.appearance = appearance;
        this.listener = listener;
        this.selectedPosition = progress.getCurrentPosition();
        setClickable(true);
        setFocusable(true);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        updateContentDescription();
    }

    public void setProgress(ExplorationProgress progress) {
        WorldPosition before = this.progress.getCurrentPosition();
        WorldPosition after = progress.getCurrentPosition();
        int deltaX = after.getX() - before.getX();
        int deltaY = after.getY() - before.getY();
        if (Math.abs(deltaX) + Math.abs(deltaY) == 1) {
            animation.walk(deltaX, deltaY, SystemClock.uptimeMillis());
        }
        this.progress = progress;
        updateContentDescription();
        invalidate();
    }

    public void showBlockedMovement(int deltaX, int deltaY) {
        if (Math.abs(deltaX) + Math.abs(deltaY) == 1) {
            animation.block(deltaX, deltaY, SystemClock.uptimeMillis());
            invalidate();
        }
    }

    public void setSelectedPosition(WorldPosition selectedPosition) {
        this.selectedPosition = selectedPosition;
        updateContentDescription();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(
                resolveSize(UiKit.dp(getContext(), 360), widthMeasureSpec),
                resolveSize(UiKit.dp(getContext(), 360), heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawBackdrop(canvas);
        projection = IsometricProjection.fit(
                map.getWidth(), map.getHeight(), getWidth(), getHeight() - UiKit.dp(getContext(), 8),
                UiKit.dp(getContext(), 78)
        );
        drawTerrain(canvas);
        drawRegionBorders(canvas);
        drawSelection(canvas);
        drawSceneObjects(canvas);
        if (!UiKit.isReducedMotion(getContext())
                && animation.isActive(SystemClock.uptimeMillis())) {
            postInvalidateOnAnimation();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP) return true;
        performClick();
        if (projection == null) return true;
        IsometricCell cell = projection.cellAt(event.getX(), event.getY()).orElse(null);
        if (cell != null) listener.onCellSelected(new WorldPosition(cell.getColumn(), cell.getRow()));
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void drawBackdrop(Canvas canvas) {
        paint.setShader(new LinearGradient(
                0f, 0f, 0f, getHeight(),
                Color.rgb(29, 42, 49),
                Color.rgb(9, 14, 18),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), paint);
        paint.setShader(null);
        paint.setColor(Color.argb(32, 211, 153, 62));
        canvas.drawOval(new RectF(-getWidth() * 0.2f, -getHeight() * 0.2f,
                getWidth() * 0.85f, getHeight() * 0.38f), paint);
    }

    private void drawTerrain(Canvas canvas) {
        for (int depth = 0; depth <= map.getWidth() + map.getHeight() - 2; depth++) {
            for (int row = 0; row < map.getHeight(); row++) {
                int column = depth - row;
                if (column < 0 || column >= map.getWidth()) continue;
                WorldPosition position = new WorldPosition(column, row);
                ExplorationTile tile = map.getTile(position);
                float centerX = projection.centerX(column, row);
                float centerY = surfaceCenterY(column, row);
                int color = terrainColor(tile.getTerrain(), (column + row) % 2 == 0);
                drawTileSides(canvas, centerX, centerY, tile.getTerrain(), color);
                diamond(centerX, centerY);

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color);
                canvas.drawPath(diamond, paint);
                drawTerrainTexture(canvas, tile.getTerrain(), column, row, centerX, centerY);
                drawTerrainDetail(canvas, tile.getTerrain(), column, row, centerX, centerY);

                if (!progress.hasVisited(position)) {
                    paint.setColor(Color.argb(
                            IsometricTerrainVisuals.terrainFogOpacity(false), 7, 11, 16
                    ));
                    canvas.drawPath(diamond, paint);
                }

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 1)));
                paint.setColor(Color.argb(46, 236, 226, 198));
                canvas.drawPath(diamond, paint);
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawTileSides(
            Canvas canvas,
            float centerX,
            float centerY,
            TerrainType terrain,
            int surfaceColor
    ) {
        float halfWidth = projection.getTileWidth() * 0.5f;
        float halfHeight = projection.getTileHeight() * 0.5f;
        float thickness = projection.getTileHeight()
                * IsometricTerrainVisuals.thickness(terrainMaterial(terrain));

        paint.setStyle(Paint.Style.FILL);
        side.reset();
        side.moveTo(centerX - halfWidth, centerY);
        side.lineTo(centerX, centerY + halfHeight);
        side.lineTo(centerX, centerY + halfHeight + thickness);
        side.lineTo(centerX - halfWidth, centerY + thickness);
        side.close();
        paint.setShader(new LinearGradient(
                centerX - halfWidth, centerY, centerX, centerY + halfHeight + thickness,
                shade(surfaceColor, 0.82f), shade(surfaceColor, 0.40f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(side, paint);
        paint.setShader(null);

        side.reset();
        side.moveTo(centerX, centerY + halfHeight);
        side.lineTo(centerX + halfWidth, centerY);
        side.lineTo(centerX + halfWidth, centerY + thickness);
        side.lineTo(centerX, centerY + halfHeight + thickness);
        side.close();
        paint.setShader(new LinearGradient(
                centerX + halfWidth, centerY, centerX, centerY + halfHeight + thickness,
                shade(surfaceColor, 0.57f), shade(surfaceColor, 0.26f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(side, paint);
        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, thickness * 0.10f));
        paint.setColor(Color.argb(88, 26, 21, 17));
        canvas.drawLine(centerX - halfWidth, centerY + thickness * 0.52f,
                centerX, centerY + halfHeight + thickness * 0.52f, paint);
        canvas.drawLine(centerX, centerY + halfHeight + thickness * 0.52f,
                centerX + halfWidth, centerY + thickness * 0.52f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawTerrainTexture(
            Canvas canvas, TerrainType terrain, int column, int row,
            float centerX, float centerY
    ) {
        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.TERRAIN_MATERIALS);
        if (atlas == null) return;
        Rect source = sourceBounds(atlas,
                IsometricSpriteAtlas.terrain(terrainMaterial(terrain)));
        int variant = IsometricTerrainVisuals.textureVariant(column, row);
        int horizontalInset = Math.max(1, source.width() / 7);
        int verticalInset = Math.max(1, source.height() / 7);
        int offsetX = (variant & 1) == 0 ? 0 : horizontalInset;
        int offsetY = (variant & 2) == 0 ? 0 : verticalInset;
        Rect sample = new Rect(source.left + offsetX, source.top + offsetY,
                source.right - horizontalInset + offsetX,
                source.bottom - verticalInset + offsetY);
        RectF destination = new RectF(
                centerX - projection.getTileWidth() * 0.5f,
                centerY - projection.getTileHeight() * 0.5f,
                centerX + projection.getTileWidth() * 0.5f,
                centerY + projection.getTileHeight() * 0.5f
        );
        int savedCanvas = canvas.save();
        canvas.clipPath(diamond);
        paint.setShader(null);
        paint.setColor(Color.WHITE);
        paint.setAlpha(255);
        canvas.drawBitmap(atlas, sample, destination, paint);
        paint.setShader(new LinearGradient(
                destination.left, destination.top, destination.right, destination.bottom,
                Color.argb(36, 251, 225, 175), Color.argb(62, 5, 9, 12),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(destination, paint);
        paint.setShader(null);
        canvas.restoreToCount(savedCanvas);
    }

    private void drawTerrainDetail(
            Canvas canvas,
            TerrainType terrain,
            int column,
            int row,
            float centerX,
            float centerY
    ) {
        if ((column * 11 + row * 7) % 3 != 0) return;
        float width = projection.getTileWidth();
        float height = projection.getTileHeight();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, height * 0.06f));
        switch (terrain) {
            case WATER:
                paint.setColor(Color.argb(90, 171, 211, 228));
                canvas.drawLine(centerX - width * 0.18f, centerY,
                        centerX + width * 0.17f, centerY + height * 0.06f, paint);
                break;
            case FOREST:
                paint.setColor(Color.argb(105, 15, 49, 31));
                canvas.drawLine(centerX, centerY - height * 0.20f,
                        centerX, centerY + height * 0.16f, paint);
                canvas.drawLine(centerX, centerY - height * 0.12f,
                        centerX - width * 0.10f, centerY + height * 0.02f, paint);
                canvas.drawLine(centerX, centerY - height * 0.12f,
                        centerX + width * 0.10f, centerY + height * 0.02f, paint);
                break;
            case ROAD:
                paint.setColor(Color.argb(80, 236, 208, 150));
                canvas.drawLine(centerX - width * 0.22f, centerY - height * 0.08f,
                        centerX + width * 0.22f, centerY + height * 0.08f, paint);
                break;
            default:
                paint.setColor(Color.argb(65, 30, 26, 23));
                canvas.drawPoint(centerX, centerY, paint);
                break;
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawRegionBorders(Canvas canvas) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, UiKit.dp(getContext(), 2)));
        paint.setColor(Color.argb(195, 230, 194, 119));

        int vertical = Math.min(6, map.getWidth());
        if (vertical > 0 && vertical < map.getWidth()) {
            for (int row = 0; row < map.getHeight(); row++) {
                float x = projection.centerX(vertical - 1, row);
                float y = surfaceCenterY(vertical - 1, row);
                canvas.drawLine(x + projection.getTileWidth() * 0.5f, y,
                        x, y + projection.getTileHeight() * 0.5f, paint);
            }
        }

        int horizontal = Math.min(4, map.getHeight());
        if (horizontal > 0 && horizontal < map.getHeight()) {
            for (int column = 0; column < map.getWidth(); column++) {
                float x = projection.centerX(column, horizontal - 1);
                float y = surfaceCenterY(column, horizontal - 1);
                canvas.drawLine(x, y + projection.getTileHeight() * 0.5f,
                        x - projection.getTileWidth() * 0.5f, y, paint);
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSceneObjects(Canvas canvas) {
        for (int depth = 0; depth <= map.getWidth() + map.getHeight() - 2; depth++) {
            for (int row = 0; row < map.getHeight(); row++) {
                int column = depth - row;
                if (column < 0 || column >= map.getWidth()) continue;
                WorldPosition position = new WorldPosition(column, row);
                ExplorationLocation location = map.findLocationAt(position).orElse(null);
                boolean isPlayer = progress.getCurrentPosition().equals(position);
                float centerX = projection.centerX(column, row);
                float groundY = surfaceCenterY(column, row)
                        + projection.getTileHeight() * 0.16f;

                if (location == null && !isPlayer) {
                    drawFoliage(canvas, map.getTile(position).getTerrain(),
                            position, centerX, groundY);
                }
                if (location != null) drawLocation(canvas, location, centerX, groundY);
                if (isPlayer) drawPlayer(canvas, centerX, groundY);
            }
        }
    }

    private void drawFoliage(
            Canvas canvas,
            TerrainType terrain,
            WorldPosition position,
            float centerX,
            float groundY
    ) {
        IsometricSpriteAtlas.Foliage variety;
        switch (terrain) {
            case FOREST:
                variety = (position.getX() + position.getY()) % 2 == 0
                        ? IsometricSpriteAtlas.Foliage.OAK : IsometricSpriteAtlas.Foliage.PINE;
                break;
            case SWAMP:
                if ((position.getX() * 7 + position.getY() * 3) % 3 != 0) return;
                variety = IsometricSpriteAtlas.Foliage.WILLOW;
                break;
            case HILLS:
                if ((position.getX() + position.getY() * 2) % 3 != 0) return;
                variety = IsometricSpriteAtlas.Foliage.ROCKS;
                break;
            default:
                return;
        }

        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.FOLIAGE);
        if (atlas == null) return;
        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.foliage(variety);
        Rect source = sourceBounds(atlas, tile);
        float height = projection.getTileWidth()
                * (variety == IsometricSpriteAtlas.Foliage.ROCKS ? 0.92f : 1.60f);
        float width = height * source.width() / source.height();
        paint.setColor(Color.argb(90, 0, 0, 0));
        canvas.drawOval(new RectF(
                centerX - width * 0.30f, groundY - projection.getTileHeight() * 0.10f,
                centerX + width * 0.30f, groundY + projection.getTileHeight() * 0.17f
        ), paint);
        paint.setColor(Color.WHITE);
        paint.setAlpha(IsometricTerrainVisuals.foliageOpacity(progress.hasVisited(position)));
        canvas.drawBitmap(atlas, source, new RectF(
                centerX - width * 0.50f, groundY - height,
                centerX + width * 0.50f, groundY
        ), paint);
        paint.setAlpha(255);
    }

    private void drawLocation(
            Canvas canvas,
            ExplorationLocation location,
            float centerX,
            float groundY
    ) {
        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.LANDMARKS);
        if (atlas == null) return;
        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.landmark(landmark(location.getType()));
        Rect source = sourceBounds(atlas, tile);
        float width = projection.getTileWidth()
                * (location.getType() == LocationType.CITY ? 1.93f : 1.72f);
        float height = width * source.height() / source.width();
        boolean discovered = progress.hasDiscoveredLocation(location.getId());

        paint.setColor(Color.argb(discovered ? 110 : 75, 0, 0, 0));
        canvas.drawOval(new RectF(
                centerX - width * 0.37f, groundY - projection.getTileHeight() * 0.16f,
                centerX + width * 0.37f, groundY + projection.getTileHeight() * 0.23f
        ), paint);
        if (discovered) {
            paint.setColor(locationColor(location.getType()));
            paint.setAlpha(85);
            canvas.drawOval(new RectF(
                    centerX - width * 0.42f, groundY - projection.getTileHeight() * 0.22f,
                    centerX + width * 0.42f, groundY + projection.getTileHeight() * 0.18f
            ), paint);
        }
        paint.setAlpha(discovered ? 255 : 165);
        canvas.drawBitmap(atlas, source, new RectF(
                centerX - width * 0.50f, groundY - height,
                centerX + width * 0.50f, groundY
        ), paint);
        paint.setAlpha(255);
    }

    private void drawSelection(Canvas canvas) {
        if (selectedPosition == null) return;
        float centerX = projection.centerX(selectedPosition.getX(), selectedPosition.getY());
        float centerY = surfaceCenterY(selectedPosition.getX(), selectedPosition.getY());
        diamond(centerX, centerY);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(46, 237, 180, 79));
        canvas.drawPath(diamond, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, UiKit.dp(getContext(), 2)));
        paint.setColor(UiKit.primaryColor(getContext()));
        canvas.drawPath(diamond, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawPlayer(Canvas canvas, float centerX, float groundY) {
        float tileWidth = projection.getTileWidth();
        IsometricAnimation.Pose pose = animation.sample(
                SystemClock.uptimeMillis(), UiKit.isReducedMotion(getContext())
        );
        if (pose.getAction() == IsometricAnimation.Action.WALK) {
            float remaining = 1f - pose.getTravelProgress();
            centerX -= (pose.getFacing().getDeltaX() - pose.getFacing().getDeltaY())
                    * tileWidth * 0.5f * remaining;
            groundY -= (pose.getFacing().getDeltaX() + pose.getFacing().getDeltaY())
                    * projection.getTileHeight() * 0.5f * remaining;
        }

        paint.setColor(Color.argb(112, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - tileWidth * 0.30f,
                groundY - projection.getTileHeight() * 0.12f,
                centerX + tileWidth * 0.30f,
                groundY + projection.getTileHeight() * 0.20f), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, projection.getTileHeight() * 0.10f));
        paint.setColor(UiKit.primaryColor(getContext()));
        canvas.drawOval(new RectF(centerX - tileWidth * 0.38f,
                groundY - projection.getTileHeight() * 0.28f,
                centerX + tileWidth * 0.38f,
                groundY + projection.getTileHeight() * 0.25f), paint);
        paint.setStyle(Paint.Style.FILL);
        IsometricCharacterRenderer.draw(
                getContext(), canvas, paint, appearance,
                centerX, groundY, tileWidth * 1.62f, pose
        );
    }

    private int terrainColor(TerrainType terrain, boolean alternate) {
        int delta = alternate ? 7 : 0;
        switch (terrain) {
            case ROAD: return Color.rgb(112 + delta, 91 + delta, 63 + delta);
            case GRASSLAND: return Color.rgb(91 + delta, 112 + delta, 57 + delta);
            case FOREST: return Color.rgb(35 + delta, 83 + delta, 52 + delta);
            case HILLS: return Color.rgb(105 + delta, 91 + delta, 77 + delta);
            case SWAMP: return Color.rgb(62 + delta, 82 + delta, 63 + delta);
            case WATER:
            default: return Color.rgb(38 + delta, 72 + delta, 96 + delta);
        }
    }

    private IsometricSpriteAtlas.Terrain terrainMaterial(TerrainType terrain) {
        switch (terrain) {
            case ROAD: return IsometricSpriteAtlas.Terrain.ROAD;
            case GRASSLAND: return IsometricSpriteAtlas.Terrain.GRASSLAND;
            case FOREST: return IsometricSpriteAtlas.Terrain.FOREST;
            case HILLS: return IsometricSpriteAtlas.Terrain.HILLS;
            case SWAMP: return IsometricSpriteAtlas.Terrain.SWAMP;
            case WATER:
            default: return IsometricSpriteAtlas.Terrain.WATER;
        }
    }

    private float surfaceCenterY(int column, int row) {
        TerrainType terrain = map.getTile(new WorldPosition(column, row)).getTerrain();
        return projection.centerY(column, row) - projection.getTileHeight()
                * IsometricTerrainVisuals.surfaceLift(terrainMaterial(terrain));
    }

    private int locationColor(LocationType type) {
        switch (type) {
            case CITY: return Color.rgb(58, 126, 176);
            case DUNGEON: return Color.rgb(151, 58, 61);
            case RUIN: return Color.rgb(121, 112, 101);
            case POINT_OF_INTEREST:
            default: return Color.rgb(181, 133, 48);
        }
    }

    private IsometricSpriteAtlas.Landmark landmark(LocationType type) {
        switch (type) {
            case CITY: return IsometricSpriteAtlas.Landmark.CITY;
            case DUNGEON: return IsometricSpriteAtlas.Landmark.DUNGEON;
            case RUIN: return IsometricSpriteAtlas.Landmark.RUIN;
            case POINT_OF_INTEREST:
            default: return IsometricSpriteAtlas.Landmark.POINT_OF_INTEREST;
        }
    }

    private Rect sourceBounds(Bitmap atlas, IsometricSpriteAtlas.Tile tile) {
        return new Rect(
                tile.left(atlas.getWidth()), tile.top(atlas.getHeight()),
                tile.right(atlas.getWidth()), tile.bottom(atlas.getHeight())
        );
    }

    private int shade(int color, float amount) {
        return Color.rgb(
                Math.round(Color.red(color) * amount),
                Math.round(Color.green(color) * amount),
                Math.round(Color.blue(color) * amount)
        );
    }

    private void diamond(float centerX, float centerY) {
        float halfWidth = projection.getTileWidth() * 0.5f;
        float halfHeight = projection.getTileHeight() * 0.5f;
        diamond.reset();
        diamond.moveTo(centerX, centerY - halfHeight);
        diamond.lineTo(centerX + halfWidth, centerY);
        diamond.lineTo(centerX, centerY + halfHeight);
        diamond.lineTo(centerX - halfWidth, centerY);
        diamond.close();
    }

    private void updateContentDescription() {
        WorldPosition current = progress.getCurrentPosition();
        String selection = selectedPosition == null ? ""
                : " Célula selecionada " + (selectedPosition.getX() + 1) + ", "
                        + (selectedPosition.getY() + 1) + ".";
        setContentDescription(
                "Mapa isométrico 2.5D da Fronteira com árvores visíveis, terreno texturizado, "
                        + "rochas, cidades, masmorras e ruínas em relevo. Doze por oito células. Personagem em "
                        + (current.getX() + 1) + ", " + (current.getY() + 1) + "."
                        + selection + " Aparência: " + appearance.getBodyType()
                        + ", pele " + appearance.getSkinTone()
                        + ", cabelo " + appearance.getHairStyle() + "."
        );
    }
}
