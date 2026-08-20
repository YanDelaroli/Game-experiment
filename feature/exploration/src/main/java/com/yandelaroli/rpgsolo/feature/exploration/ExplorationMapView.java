package com.yandelaroli.rpgsolo.feature.exploration;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

import com.yandelaroli.rpgsolo.core.exploration.ExplorationLocation;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationMap;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationTile;
import com.yandelaroli.rpgsolo.core.exploration.LocationType;
import com.yandelaroli.rpgsolo.core.exploration.TerrainType;
import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.IsometricCell;
import com.yandelaroli.rpgsolo.core.media.IsometricProjection;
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
        this.progress = progress;
        updateContentDescription();
        invalidate();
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
                resolveSize(UiKit.dp(getContext(), 320), heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawBackdrop(canvas);
        projection = IsometricProjection.fit(
                map.getWidth(), map.getHeight(), getWidth(), getHeight() - UiKit.dp(getContext(), 8),
                UiKit.dp(getContext(), 52)
        );
        drawTerrain(canvas);
        drawRegionBorders(canvas);
        drawSelection(canvas);
        drawLocations(canvas);
        drawPlayer(canvas);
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
                float centerY = projection.centerY(column, row);
                diamond(centerX, centerY);

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(terrainColor(tile.getTerrain(), (column + row) % 2 == 0));
                canvas.drawPath(diamond, paint);
                drawTerrainDetail(canvas, tile.getTerrain(), column, row, centerX, centerY);

                if (!progress.hasVisited(position)) {
                    paint.setColor(Color.argb(145, 7, 11, 16));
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
                float y = projection.centerY(vertical - 1, row);
                canvas.drawLine(x + projection.getTileWidth() * 0.5f, y,
                        x, y + projection.getTileHeight() * 0.5f, paint);
            }
        }

        int horizontal = Math.min(4, map.getHeight());
        if (horizontal > 0 && horizontal < map.getHeight()) {
            for (int column = 0; column < map.getWidth(); column++) {
                float x = projection.centerX(column, horizontal - 1);
                float y = projection.centerY(column, horizontal - 1);
                canvas.drawLine(x, y + projection.getTileHeight() * 0.5f,
                        x - projection.getTileWidth() * 0.5f, y, paint);
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawLocations(Canvas canvas) {
        for (ExplorationLocation location : map.getLocations()) {
            int column = location.getPosition().getX();
            int row = location.getPosition().getY();
            float centerX = projection.centerX(column, row);
            float centerY = projection.centerY(column, row) - projection.getTileHeight() * 0.36f;
            float radius = Math.max(UiKit.dp(getContext(), 7), projection.getTileHeight() * 0.35f);
            boolean discovered = progress.hasDiscoveredLocation(location.getId());

            paint.setColor(Color.argb(95, 0, 0, 0));
            canvas.drawOval(new RectF(centerX - radius, centerY + radius * 0.72f,
                    centerX + radius, centerY + radius * 1.18f), paint);
            paint.setColor(discovered ? locationColor(location.getType()) : Color.rgb(78, 84, 92));
            canvas.drawCircle(centerX, centerY, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.5f, radius * 0.14f));
            paint.setColor(discovered ? Color.WHITE : UiKit.mutedColor(getContext()));
            canvas.drawCircle(centerX, centerY, radius, paint);
            paint.setStyle(Paint.Style.FILL);

            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(radius * 1.10f);
            paint.setFakeBoldText(true);
            paint.setColor(Color.WHITE);
            canvas.drawText(discovered ? locationLetter(location.getType()) : "?",
                    centerX, centerY + radius * 0.40f, paint);
            paint.setFakeBoldText(false);
        }
    }

    private void drawSelection(Canvas canvas) {
        if (selectedPosition == null) return;
        float centerX = projection.centerX(selectedPosition.getX(), selectedPosition.getY());
        float centerY = projection.centerY(selectedPosition.getX(), selectedPosition.getY());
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

    private void drawPlayer(Canvas canvas) {
        WorldPosition position = progress.getCurrentPosition();
        float centerX = projection.centerX(position.getX(), position.getY());
        float groundY = projection.centerY(position.getX(), position.getY())
                + projection.getTileHeight() * 0.16f;
        float tileWidth = projection.getTileWidth();

        paint.setColor(Color.argb(112, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - tileWidth * 0.30f,
                groundY - projection.getTileHeight() * 0.12f,
                centerX + tileWidth * 0.30f,
                groundY + projection.getTileHeight() * 0.20f), paint);

        Bitmap sprite = FantasyArt.sprite(getContext(), FantasyArt.Sprite.ADVENTURER);
        if (sprite == null) {
            paint.setColor(Color.rgb(55, 112, 158));
            canvas.drawCircle(centerX, groundY - tileWidth * 0.38f, tileWidth * 0.25f, paint);
            return;
        }
        float height = tileWidth * 1.62f;
        float width = height * sprite.getWidth() / sprite.getHeight();
        canvas.drawBitmap(sprite, null, new RectF(
                centerX - width * 0.5f, groundY - height,
                centerX + width * 0.5f, groundY
        ), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, projection.getTileHeight() * 0.10f));
        paint.setColor(UiKit.primaryColor(getContext()));
        canvas.drawOval(new RectF(centerX - tileWidth * 0.38f,
                groundY - projection.getTileHeight() * 0.28f,
                centerX + tileWidth * 0.38f,
                groundY + projection.getTileHeight() * 0.25f), paint);
        paint.setStyle(Paint.Style.FILL);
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

    private int locationColor(LocationType type) {
        switch (type) {
            case CITY: return Color.rgb(58, 126, 176);
            case DUNGEON: return Color.rgb(151, 58, 61);
            case RUIN: return Color.rgb(121, 112, 101);
            case POINT_OF_INTEREST:
            default: return Color.rgb(181, 133, 48);
        }
    }

    private String locationLetter(LocationType type) {
        switch (type) {
            case CITY: return "C";
            case DUNGEON: return "M";
            case RUIN: return "R";
            case POINT_OF_INTEREST:
            default: return "P";
        }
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
                "Mapa isométrico 2.5D da Fronteira, doze por oito células. Personagem em "
                        + (current.getX() + 1) + ", " + (current.getY() + 1) + "."
                        + selection + " Aparência: " + appearance.getBodyType() + "."
        );
    }
}
