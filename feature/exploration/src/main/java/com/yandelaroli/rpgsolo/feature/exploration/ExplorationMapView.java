package com.yandelaroli.rpgsolo.feature.exploration;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import com.yandelaroli.rpgsolo.core.exploration.ExplorationLocation;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationMap;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationTile;
import com.yandelaroli.rpgsolo.core.exploration.LocationType;
import com.yandelaroli.rpgsolo.core.exploration.TerrainType;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class ExplorationMapView extends View {
    public interface CellListener {
        void onCellSelected(WorldPosition position);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ExplorationMap map;
    private final Appearance appearance;
    private final CellListener listener;
    private ExplorationProgress progress;
    private WorldPosition selectedPosition;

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
        setBackgroundColor(UiKit.backgroundColor(context));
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
        float cellWidth = getWidth() / (float) map.getWidth();
        float cellHeight = getHeight() / (float) map.getHeight();
        drawTerrain(canvas, cellWidth, cellHeight);
        drawRegionBorders(canvas, cellWidth, cellHeight);
        drawLocations(canvas, cellWidth, cellHeight);
        drawSelection(canvas, cellWidth, cellHeight);
        drawPlayer(canvas, cellWidth, cellHeight);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP) return true;
        performClick();
        float cellWidth = getWidth() / (float) map.getWidth();
        float cellHeight = getHeight() / (float) map.getHeight();
        int x = Math.max(0, Math.min(map.getWidth() - 1, (int) (event.getX() / Math.max(1f, cellWidth))));
        int y = Math.max(0, Math.min(map.getHeight() - 1, (int) (event.getY() / Math.max(1f, cellHeight))));
        listener.onCellSelected(new WorldPosition(x, y));
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void drawTerrain(Canvas canvas, float cellWidth, float cellHeight) {
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                WorldPosition position = new WorldPosition(x, y);
                ExplorationTile tile = map.getTile(position);
                float left = x * cellWidth;
                float top = y * cellHeight;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(terrainColor(tile.getTerrain(), (x + y) % 2 == 0));
                canvas.drawRect(left, top, left + cellWidth, top + cellHeight, paint);
                if (!progress.hasVisited(position)) {
                    paint.setColor(Color.argb(125, 8, 12, 17));
                    canvas.drawRect(left, top, left + cellWidth, top + cellHeight, paint);
                }
            }
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 1)));
        paint.setColor(Color.argb(48, 255, 255, 255));
        for (int x = 0; x <= map.getWidth(); x++) {
            canvas.drawLine(x * cellWidth, 0, x * cellWidth, getHeight(), paint);
        }
        for (int y = 0; y <= map.getHeight(); y++) {
            canvas.drawLine(0, y * cellHeight, getWidth(), y * cellHeight, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawRegionBorders(Canvas canvas, float cellWidth, float cellHeight) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(3f, UiKit.dp(getContext(), 2)));
        paint.setColor(Color.argb(175, 230, 194, 119));
        canvas.drawLine(6 * cellWidth, 0, 6 * cellWidth, getHeight(), paint);
        canvas.drawLine(0, 4 * cellHeight, getWidth(), 4 * cellHeight, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawLocations(Canvas canvas, float cellWidth, float cellHeight) {
        for (ExplorationLocation location : map.getLocations()) {
            float centerX = (location.getPosition().getX() + 0.5f) * cellWidth;
            float centerY = (location.getPosition().getY() + 0.5f) * cellHeight;
            float radius = Math.min(cellWidth, cellHeight) * 0.25f;
            boolean discovered = progress.hasDiscoveredLocation(location.getId());

            paint.setColor(discovered ? locationColor(location.getType()) : Color.rgb(78, 84, 92));
            canvas.drawCircle(centerX, centerY, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.5f, radius * 0.16f));
            paint.setColor(discovered ? Color.WHITE : UiKit.mutedColor(getContext()));
            canvas.drawCircle(centerX, centerY, radius, paint);
            paint.setStyle(Paint.Style.FILL);

            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(radius * 1.15f);
            paint.setFakeBoldText(true);
            paint.setColor(Color.WHITE);
            canvas.drawText(discovered ? locationLetter(location.getType()) : "?", centerX, centerY + radius * 0.40f, paint);
            paint.setFakeBoldText(false);
        }
    }

    private void drawSelection(Canvas canvas, float cellWidth, float cellHeight) {
        if (selectedPosition == null) return;
        float left = selectedPosition.getX() * cellWidth;
        float top = selectedPosition.getY() * cellHeight;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(3f, UiKit.dp(getContext(), 2)));
        paint.setColor(UiKit.primaryColor(getContext()));
        canvas.drawRoundRect(
                new RectF(left + 2f, top + 2f, left + cellWidth - 2f, top + cellHeight - 2f),
                5f,
                5f,
                paint
        );
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawPlayer(Canvas canvas, float cellWidth, float cellHeight) {
        WorldPosition position = progress.getCurrentPosition();
        float centerX = (position.getX() + 0.5f) * cellWidth;
        float centerY = (position.getY() + 0.56f) * cellHeight;
        float unit = Math.min(cellWidth, cellHeight);

        paint.setColor(Color.argb(100, 0, 0, 0));
        canvas.drawOval(new RectF(
                centerX - unit * 0.26f,
                centerY + unit * 0.18f,
                centerX + unit * 0.26f,
                centerY + unit * 0.33f
        ), paint);
        paint.setColor(Color.rgb(55, 112, 158));
        canvas.drawCircle(centerX, centerY + unit * 0.04f, unit * 0.25f, paint);
        paint.setColor(Color.parseColor(appearance.getSkinTone().getColorHex()));
        canvas.drawCircle(centerX, centerY - unit * 0.19f, unit * 0.15f, paint);
        paint.setColor(UiKit.primaryColor(getContext()));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, unit * 0.06f));
        canvas.drawCircle(centerX, centerY, unit * 0.37f, paint);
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

    private void updateContentDescription() {
        WorldPosition current = progress.getCurrentPosition();
        StringBuilder description = new StringBuilder(
                "Mapa de exploração. Personagem na posição "
                        + (current.getX() + 1) + ", " + (current.getY() + 1)
                        + ". " + progress.getDiscoveredLocationIds().size()
                        + " locais descobertos. "
        );
        if (selectedPosition != null) {
            ExplorationTile tile = map.getTile(selectedPosition);
            description.append("Célula selecionada ")
                    .append(selectedPosition.getX() + 1)
                    .append(", ")
                    .append(selectedPosition.getY() + 1)
                    .append(", ")
                    .append(map.getRegionAt(selectedPosition).getName())
                    .append(", terreno ")
                    .append(tile.getTerrain().getDisplayName())
                    .append(". ");
        }
        description.append("Toque em uma célula ou use os botões de viagem abaixo.");
        setContentDescription(description.toString());
    }
}
