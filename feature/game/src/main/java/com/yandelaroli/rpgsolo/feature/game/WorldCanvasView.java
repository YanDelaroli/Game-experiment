package com.yandelaroli.rpgsolo.feature.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class WorldCanvasView extends View {
    public interface PositionListener {
        void onPositionChanged(WorldPosition position);
    }

    public static final int GRID_COLUMNS = 12;
    public static final int GRID_ROWS = 8;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private WorldPosition position;
    private final Appearance appearance;
    private final PositionListener listener;

    public WorldCanvasView(Context context, WorldPosition position, Appearance appearance, PositionListener listener) {
        super(context);
        this.position = position;
        this.appearance = appearance;
        this.listener = listener;
        setBackgroundColor(Color.rgb(20, 30, 28));
        updateContentDescription();
    }

    public void move(int deltaX, int deltaY) {
        WorldPosition next = position.move(deltaX, deltaY, GRID_COLUMNS - 1, GRID_ROWS - 1);
        if (!next.equals(position)) {
            position = next;
            updateContentDescription();
            invalidate();
            listener.onPositionChanged(position);
            announceForAccessibility("Posição " + (position.getX() + 1) + ", " + (position.getY() + 1));
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredHeight = UiKit.dp(getContext(), 300);
        setMeasuredDimension(resolveSize(UiKit.dp(getContext(), 360), widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cellWidth = getWidth() / (float) GRID_COLUMNS;
        float cellHeight = getHeight() / (float) GRID_ROWS;

        for (int row = 0; row < GRID_ROWS; row++) {
            for (int column = 0; column < GRID_COLUMNS; column++) {
                boolean alternate = (row + column) % 2 == 0;
                paint.setColor(alternate ? Color.rgb(42, 70, 55) : Color.rgb(38, 64, 50));
                canvas.drawRect(column * cellWidth, row * cellHeight, (column + 1) * cellWidth, (row + 1) * cellHeight, paint);
            }
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        paint.setColor(Color.argb(35, 255, 255, 255));
        for (int column = 0; column <= GRID_COLUMNS; column++) {
            canvas.drawLine(column * cellWidth, 0, column * cellWidth, getHeight(), paint);
        }
        for (int row = 0; row <= GRID_ROWS; row++) {
            canvas.drawLine(0, row * cellHeight, getWidth(), row * cellHeight, paint);
        }
        paint.setStyle(Paint.Style.FILL);

        drawCampfire(canvas, cellWidth * 2.5f, cellHeight * 2.5f, Math.min(cellWidth, cellHeight));
        drawRuin(canvas, cellWidth * 9f, cellHeight * 1.4f, cellWidth, cellHeight);
        drawTrees(canvas, cellWidth, cellHeight);
        drawPlayer(canvas, cellWidth, cellHeight);
    }

    private void drawPlayer(Canvas canvas, float cellWidth, float cellHeight) {
        float centerX = (position.getX() + 0.5f) * cellWidth;
        float centerY = (position.getY() + 0.55f) * cellHeight;
        float unit = Math.min(cellWidth, cellHeight);

        paint.setColor(Color.argb(90, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - unit * 0.28f, centerY + unit * 0.24f, centerX + unit * 0.28f, centerY + unit * 0.39f), paint);
        paint.setColor(Color.rgb(58, 96, 126));
        canvas.drawRoundRect(new RectF(centerX - unit * 0.24f, centerY - unit * 0.02f, centerX + unit * 0.24f, centerY + unit * 0.30f), unit * 0.08f, unit * 0.08f, paint);
        paint.setColor(Color.parseColor(appearance.getSkinTone().getColorHex()));
        canvas.drawCircle(centerX, centerY - unit * 0.16f, unit * 0.18f, paint);
        paint.setColor(Color.parseColor(appearance.getHairColor().getColorHex()));
        if (appearance.getHairStyle() != Appearance.HairStyle.SHAVED) {
            canvas.drawArc(new RectF(centerX - unit * 0.18f, centerY - unit * 0.37f, centerX + unit * 0.18f, centerY - unit * 0.02f), 180f, 180f, true, paint);
        }
        paint.setColor(UiKit.primaryColor(getContext()));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, unit * 0.05f));
        canvas.drawCircle(centerX, centerY, unit * 0.38f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawCampfire(Canvas canvas, float centerX, float centerY, float unit) {
        paint.setColor(Color.rgb(86, 62, 43));
        paint.setStrokeWidth(unit * 0.12f);
        canvas.drawLine(centerX - unit * 0.27f, centerY + unit * 0.20f, centerX + unit * 0.27f, centerY - unit * 0.05f, paint);
        canvas.drawLine(centerX - unit * 0.27f, centerY - unit * 0.05f, centerX + unit * 0.27f, centerY + unit * 0.20f, paint);
        paint.setColor(Color.rgb(235, 107, 48));
        canvas.drawCircle(centerX, centerY - unit * 0.05f, unit * 0.22f, paint);
        paint.setColor(Color.rgb(247, 188, 64));
        canvas.drawCircle(centerX, centerY, unit * 0.12f, paint);
    }

    private void drawRuin(Canvas canvas, float left, float top, float cellWidth, float cellHeight) {
        paint.setColor(Color.rgb(91, 96, 91));
        canvas.drawRect(left, top, left + cellWidth * 1.8f, top + cellHeight * 0.35f, paint);
        canvas.drawRect(left, top, left + cellWidth * 0.35f, top + cellHeight * 1.5f, paint);
        canvas.drawRect(left + cellWidth * 1.45f, top, left + cellWidth * 1.8f, top + cellHeight, paint);
    }

    private void drawTrees(Canvas canvas, float cellWidth, float cellHeight) {
        int[][] trees = {{1, 6}, {3, 6}, {8, 5}, {10, 6}, {11, 3}, {6, 1}};
        for (int[] tree : trees) {
            float x = (tree[0] + 0.5f) * cellWidth;
            float y = (tree[1] + 0.5f) * cellHeight;
            paint.setColor(Color.rgb(72, 49, 36));
            canvas.drawRect(x - cellWidth * 0.06f, y, x + cellWidth * 0.06f, y + cellHeight * 0.30f, paint);
            paint.setColor(Color.rgb(28, 83, 49));
            canvas.drawCircle(x, y - cellHeight * 0.05f, Math.min(cellWidth, cellHeight) * 0.25f, paint);
        }
    }

    private void updateContentDescription() {
        setContentDescription(
                "Cena 2D do acampamento. Personagem na posição "
                        + (position.getX() + 1) + ", " + (position.getY() + 1)
                        + ". Use os quatro botões de movimento abaixo."
        );
    }
}
