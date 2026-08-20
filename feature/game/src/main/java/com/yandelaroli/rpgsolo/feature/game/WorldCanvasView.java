package com.yandelaroli.rpgsolo.feature.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.FantasyAudio;
import com.yandelaroli.rpgsolo.core.media.IsometricProjection;
import com.yandelaroli.rpgsolo.core.media.SoundCue;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class WorldCanvasView extends View {
    public interface PositionListener {
        void onPositionChanged(WorldPosition position);
    }

    public static final int GRID_COLUMNS = 12;
    public static final int GRID_ROWS = 8;

    private static final int[][] TREES = {{1, 6}, {3, 6}, {8, 5}, {10, 6}, {11, 3}, {6, 1}};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path path = new Path();
    private WorldPosition position;
    private final Appearance appearance;
    private final PositionListener listener;
    private IsometricProjection projection;

    public WorldCanvasView(Context context, WorldPosition position, Appearance appearance, PositionListener listener) {
        super(context);
        this.position = position;
        this.appearance = appearance;
        this.listener = listener;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        updateContentDescription();
    }

    public void move(int deltaX, int deltaY) {
        WorldPosition next = position.move(deltaX, deltaY, GRID_COLUMNS - 1, GRID_ROWS - 1);
        if (!next.equals(position)) {
            position = next;
            FantasyAudio.play(getContext(), SoundCue.STEP);
            updateContentDescription();
            invalidate();
            listener.onPositionChanged(position);
            announceForAccessibility("Posição " + (position.getX() + 1) + ", " + (position.getY() + 1));
        } else {
            FantasyAudio.play(getContext(), SoundCue.FAILURE);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredHeight = UiKit.dp(getContext(), 300);
        setMeasuredDimension(
                resolveSize(UiKit.dp(getContext(), 360), widthMeasureSpec),
                resolveSize(desiredHeight, heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawBackdrop(canvas);
        projection = IsometricProjection.fit(
                GRID_COLUMNS, GRID_ROWS, getWidth(), getHeight() - UiKit.dp(getContext(), 8),
                UiKit.dp(getContext(), 58)
        );
        drawGround(canvas);
        drawSceneObjects(canvas);
        drawMist(canvas);
        if (!UiKit.isReducedMotion(getContext())) postInvalidateOnAnimation();
    }

    private void drawBackdrop(Canvas canvas) {
        paint.setShader(new LinearGradient(
                0f, 0f, 0f, getHeight(),
                Color.rgb(32, 49, 48),
                Color.rgb(7, 13, 17),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), paint);
        paint.setShader(null);
        paint.setColor(Color.argb(45, 230, 158, 62));
        canvas.drawCircle(getWidth() * 0.24f, getHeight() * 0.13f, getWidth() * 0.32f, paint);
    }

    private void drawGround(Canvas canvas) {
        for (int depth = 0; depth <= GRID_COLUMNS + GRID_ROWS - 2; depth++) {
            for (int row = 0; row < GRID_ROWS; row++) {
                int column = depth - row;
                if (column < 0 || column >= GRID_COLUMNS) continue;
                float centerX = projection.centerX(column, row);
                float centerY = projection.centerY(column, row);
                diamond(centerX, centerY);
                int base = ((column + row) % 2 == 0) ? 0 : -5;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.rgb(50 + base, 79 + base, 58 + base));
                canvas.drawPath(path, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 1)));
                paint.setColor(Color.argb(44, 232, 222, 190));
                canvas.drawPath(path, paint);

                if ((column * 13 + row * 5) % 4 == 0) {
                    paint.setStrokeWidth(Math.max(1f, projection.getTileHeight() * 0.06f));
                    paint.setColor(Color.argb(60, 151, 171, 110));
                    canvas.drawLine(centerX - projection.getTileWidth() * 0.10f, centerY,
                            centerX + projection.getTileWidth() * 0.08f,
                            centerY - projection.getTileHeight() * 0.06f, paint);
                }
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSceneObjects(Canvas canvas) {
        for (int depth = 0; depth <= GRID_COLUMNS + GRID_ROWS - 2; depth++) {
            for (int row = 0; row < GRID_ROWS; row++) {
                int column = depth - row;
                if (column < 0 || column >= GRID_COLUMNS) continue;
                float x = projection.centerX(column, row);
                float y = projection.centerY(column, row) + projection.getTileHeight() * 0.12f;
                if (isTree(column, row)) drawTree(canvas, x, y);
                if (column == 2 && row == 2) drawCampfire(canvas, x, y);
                if (column == 9 && row == 1) drawRuin(canvas, x, y);
                if (position.getX() == column && position.getY() == row) drawPlayer(canvas, x, y);
            }
        }
    }

    private void drawPlayer(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        float pulse = UiKit.isReducedMotion(getContext())
                ? 1f : 0.88f + 0.12f * (float) Math.sin(SystemClock.uptimeMillis() / 210.0);
        paint.setColor(Color.argb(Math.round(88 * pulse), 229, 171, 68));
        canvas.drawOval(new RectF(centerX - unit * 0.40f,
                groundY - projection.getTileHeight() * 0.28f,
                centerX + unit * 0.40f,
                groundY + projection.getTileHeight() * 0.24f), paint);
        paint.setColor(Color.argb(115, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - unit * 0.30f,
                groundY - projection.getTileHeight() * 0.10f,
                centerX + unit * 0.30f,
                groundY + projection.getTileHeight() * 0.20f), paint);

        Bitmap sprite = FantasyArt.sprite(getContext(), FantasyArt.Sprite.ADVENTURER);
        if (sprite == null) {
            paint.setColor(Color.rgb(58, 96, 126));
            canvas.drawCircle(centerX, groundY - unit * 0.35f, unit * 0.25f, paint);
            return;
        }
        float height = unit * 1.64f;
        float width = height * sprite.getWidth() / sprite.getHeight();
        canvas.drawBitmap(sprite, null, new RectF(
                centerX - width * 0.5f, groundY - height,
                centerX + width * 0.5f, groundY
        ), paint);
    }

    private void drawCampfire(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        paint.setColor(Color.rgb(82, 56, 38));
        paint.setStrokeWidth(unit * 0.08f);
        canvas.drawLine(centerX - unit * 0.22f, groundY, centerX + unit * 0.22f,
                groundY - projection.getTileHeight() * 0.16f, paint);
        canvas.drawLine(centerX - unit * 0.22f, groundY - projection.getTileHeight() * 0.16f,
                centerX + unit * 0.22f, groundY, paint);

        float flicker = UiKit.isReducedMotion(getContext())
                ? 1f : 0.82f + 0.18f * (float) Math.sin(SystemClock.uptimeMillis() / 95.0);
        paint.setShader(new RadialGradient(
                centerX, groundY - unit * 0.28f, unit * 0.58f,
                new int[]{Color.argb(135, 255, 183, 62), Color.argb(0, 235, 94, 42)},
                null, Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(centerX, groundY - unit * 0.22f, unit * 0.55f, paint);
        paint.setShader(null);
        paint.setColor(Color.rgb(235, 97, 42));
        path.reset();
        path.moveTo(centerX, groundY - unit * 0.74f * flicker);
        path.lineTo(centerX + unit * 0.20f, groundY - unit * 0.10f);
        path.lineTo(centerX, groundY - unit * 0.02f);
        path.lineTo(centerX - unit * 0.18f, groundY - unit * 0.12f);
        path.close();
        canvas.drawPath(path, paint);
        paint.setColor(Color.rgb(250, 190, 66));
        canvas.drawCircle(centerX, groundY - unit * 0.18f, unit * 0.10f, paint);
    }

    private void drawRuin(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        paint.setColor(Color.argb(110, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - unit * 0.62f, groundY - unit * 0.08f,
                centerX + unit * 0.62f, groundY + unit * 0.18f), paint);
        paint.setColor(Color.rgb(90, 94, 91));
        canvas.drawRect(centerX - unit * 0.46f, groundY - unit * 1.30f,
                centerX - unit * 0.18f, groundY, paint);
        canvas.drawRect(centerX + unit * 0.18f, groundY - unit * 0.92f,
                centerX + unit * 0.46f, groundY, paint);
        paint.setColor(Color.rgb(116, 115, 105));
        canvas.drawRect(centerX - unit * 0.52f, groundY - unit * 1.34f,
                centerX - unit * 0.12f, groundY - unit * 1.22f, paint);
        canvas.drawRect(centerX + unit * 0.12f, groundY - unit * 0.96f,
                centerX + unit * 0.51f, groundY - unit * 0.84f, paint);
        paint.setColor(Color.rgb(46, 69, 48));
        canvas.drawCircle(centerX - unit * 0.20f, groundY - unit * 0.58f, unit * 0.11f, paint);
    }

    private void drawTree(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        paint.setColor(Color.argb(105, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - unit * 0.30f, groundY - unit * 0.06f,
                centerX + unit * 0.30f, groundY + unit * 0.14f), paint);
        paint.setColor(Color.rgb(69, 48, 35));
        canvas.drawRect(centerX - unit * 0.065f, groundY - unit * 0.72f,
                centerX + unit * 0.065f, groundY, paint);
        paint.setColor(Color.rgb(28, 75, 45));
        for (int layer = 0; layer < 3; layer++) {
            float top = groundY - unit * (1.36f - layer * 0.30f);
            float half = unit * (0.34f + layer * 0.08f);
            path.reset();
            path.moveTo(centerX, top);
            path.lineTo(centerX + half, top + unit * 0.58f);
            path.lineTo(centerX - half, top + unit * 0.58f);
            path.close();
            canvas.drawPath(path, paint);
        }
        paint.setColor(Color.argb(75, 126, 158, 91));
        canvas.drawLine(centerX - unit * 0.16f, groundY - unit * 1.08f,
                centerX + unit * 0.04f, groundY - unit * 1.28f, paint);
    }

    private void drawMist(Canvas canvas) {
        paint.setShader(new LinearGradient(
                0f, getHeight() * 0.72f, 0f, getHeight(),
                Color.argb(0, 154, 178, 178),
                Color.argb(52, 151, 172, 174),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0f, getHeight() * 0.70f, getWidth(), getHeight(), paint);
        paint.setShader(null);
    }

    private boolean isTree(int column, int row) {
        for (int[] tree : TREES) {
            if (tree[0] == column && tree[1] == row) return true;
        }
        return false;
    }

    private void diamond(float centerX, float centerY) {
        float halfWidth = projection.getTileWidth() * 0.5f;
        float halfHeight = projection.getTileHeight() * 0.5f;
        path.reset();
        path.moveTo(centerX, centerY - halfHeight);
        path.lineTo(centerX + halfWidth, centerY);
        path.lineTo(centerX, centerY + halfHeight);
        path.lineTo(centerX - halfWidth, centerY);
        path.close();
    }

    private void updateContentDescription() {
        setContentDescription(
                "Cena isométrica 2.5D do acampamento. Personagem na posição "
                        + (position.getX() + 1) + ", " + (position.getY() + 1)
                        + ". Aparência " + appearance.getBodyType()
                        + ". Use os quatro botões de movimento abaixo."
        );
    }
}
