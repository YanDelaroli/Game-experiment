package com.yandelaroli.rpgsolo.feature.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.FantasyAudio;
import com.yandelaroli.rpgsolo.core.media.IsometricAnimation;
import com.yandelaroli.rpgsolo.core.media.IsometricCampLayout;
import com.yandelaroli.rpgsolo.core.media.IsometricCharacterRenderer;
import com.yandelaroli.rpgsolo.core.media.IsometricProjection;
import com.yandelaroli.rpgsolo.core.media.IsometricSpriteAtlas;
import com.yandelaroli.rpgsolo.core.media.IsometricTerrainVisuals;
import com.yandelaroli.rpgsolo.core.media.SoundCue;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.WorldCollisionMap;
import com.yandelaroli.rpgsolo.core.model.WorldObstacle;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class WorldCanvasView extends View {
    public interface PositionListener {
        void onPositionChanged(WorldPosition position);
    }

    public static final int GRID_COLUMNS = IsometricCampLayout.COLUMNS;
    public static final int GRID_ROWS = IsometricCampLayout.ROWS;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path path = new Path();
    private final WorldCollisionMap collisionMap = IsometricCampLayout.createCollisionMap();
    private final IsometricAnimation animation = new IsometricAnimation();
    private WorldPosition position;
    private final Appearance appearance;
    private final PositionListener listener;
    private IsometricProjection projection;
    private String lastMovementMessage;
    private boolean lastMoveAccepted = true;

    public WorldCanvasView(Context context, WorldPosition position, Appearance appearance, PositionListener listener) {
        super(context);
        this.position = collisionMap.nearestWalkable(position);
        this.appearance = appearance;
        this.listener = listener;
        lastMovementMessage = this.position.equals(position)
                ? "Árvores, fogueiras, pilares, paredes e ruínas bloqueiam a passagem."
                : "Posição ajustada para não sobrepor um objeto do cenário.";
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        updateContentDescription();
    }

    public WorldCollisionMap.MoveResult move(int deltaX, int deltaY) {
        WorldCollisionMap.MoveResult result = collisionMap.move(position, deltaX, deltaY);
        lastMoveAccepted = result.isAccepted();
        lastMovementMessage = result.getMessage();
        long now = SystemClock.uptimeMillis();
        if (result.isAccepted()) {
            animation.walk(deltaX, deltaY, now);
            position = result.getPosition();
            FantasyAudio.play(getContext(), SoundCue.STEP);
            updateContentDescription();
            invalidate();
            listener.onPositionChanged(position);
            announceForAccessibility("Posição " + (position.getX() + 1) + ", " + (position.getY() + 1));
        } else {
            if (Math.abs(deltaX) + Math.abs(deltaY) == 1) animation.block(deltaX, deltaY, now);
            FantasyAudio.play(getContext(), SoundCue.FAILURE);
            updateContentDescription();
            invalidate();
            announceForAccessibility(result.getMessage());
        }
        return result;
    }

    public WorldPosition getPosition() { return position; }
    public String getLastMovementMessage() { return lastMovementMessage; }
    public boolean wasLastMoveAccepted() { return lastMoveAccepted; }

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
                int base = ((column + row) % 2 == 0) ? 0 : -5;
                int surfaceColor = Color.rgb(50 + base, 79 + base, 58 + base);
                drawGroundSides(canvas, centerX, centerY, surfaceColor, column, row);
                diamond(centerX, centerY);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(surfaceColor);
                canvas.drawPath(path, paint);
                drawGroundTexture(canvas, centerX, centerY, column, row);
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

    private void drawGroundSides(
            Canvas canvas, float centerX, float centerY,
            int surfaceColor, int column, int row
    ) {
        float halfWidth = projection.getTileWidth() * 0.5f;
        float halfHeight = projection.getTileHeight() * 0.5f;
        float thickness = projection.getTileHeight()
                * IsometricTerrainVisuals.thickness(campTerrain(column, row));
        paint.setStyle(Paint.Style.FILL);

        path.reset();
        path.moveTo(centerX - halfWidth, centerY);
        path.lineTo(centerX, centerY + halfHeight);
        path.lineTo(centerX, centerY + halfHeight + thickness);
        path.lineTo(centerX - halfWidth, centerY + thickness);
        path.close();
        paint.setShader(new LinearGradient(
                centerX - halfWidth, centerY, centerX, centerY + halfHeight + thickness,
                shade(surfaceColor, 0.82f), shade(surfaceColor, 0.43f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(path, paint);
        paint.setShader(null);

        path.reset();
        path.moveTo(centerX, centerY + halfHeight);
        path.lineTo(centerX + halfWidth, centerY);
        path.lineTo(centerX + halfWidth, centerY + thickness);
        path.lineTo(centerX, centerY + halfHeight + thickness);
        path.close();
        paint.setShader(new LinearGradient(
                centerX + halfWidth, centerY, centerX, centerY + halfHeight + thickness,
                shade(surfaceColor, 0.61f), shade(surfaceColor, 0.31f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(path, paint);
        paint.setShader(null);
    }

    private void drawGroundTexture(
            Canvas canvas, float centerX, float centerY, int column, int row
    ) {
        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.TERRAIN_MATERIALS);
        if (atlas == null) return;
        Rect source = sourceBounds(atlas, IsometricSpriteAtlas.terrain(campTerrain(column, row)));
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
        canvas.clipPath(path);
        paint.setColor(Color.WHITE);
        paint.setAlpha(255);
        canvas.drawBitmap(atlas, sample, destination, paint);
        paint.setShader(new LinearGradient(
                destination.left, destination.top, destination.right, destination.bottom,
                Color.argb(42, 255, 239, 194), Color.argb(69, 14, 22, 18),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(destination, paint);
        paint.setShader(null);
        canvas.restoreToCount(savedCanvas);
    }

    private IsometricSpriteAtlas.Terrain campTerrain(int column, int row) {
        if ((row == 4 && column >= 2 && column <= 9)
                || (column == 2 && row >= 1 && row <= 5)) {
            return IsometricSpriteAtlas.Terrain.ROAD;
        }
        return (column * 5 + row * 7) % 6 == 0
                ? IsometricSpriteAtlas.Terrain.FOREST
                : IsometricSpriteAtlas.Terrain.GRASSLAND;
    }

    private int shade(int color, float intensity) {
        return Color.rgb(
                Math.round(Color.red(color) * intensity),
                Math.round(Color.green(color) * intensity),
                Math.round(Color.blue(color) * intensity)
        );
    }

    private void drawSceneObjects(Canvas canvas) {
        for (int depth = 0; depth <= GRID_COLUMNS + GRID_ROWS - 2; depth++) {
            for (int row = 0; row < GRID_ROWS; row++) {
                int column = depth - row;
                if (column < 0 || column >= GRID_COLUMNS) continue;
                float x = projection.centerX(column, row);
                float y = projection.centerY(column, row) + projection.getTileHeight() * 0.12f;
                WorldObstacle obstacle = collisionMap.findObstacle(
                        new WorldPosition(column, row)
                ).orElse(null);
                if (obstacle != null) {
                    switch (obstacle.getType()) {
                        case TREE: drawTree(canvas, x, y, column, row); break;
                        case CAMPFIRE: drawCampfire(canvas, x, y); break;
                        case RUIN: drawRuin(canvas, x, y); break;
                        case PILLAR: drawPillar(canvas, x, y); break;
                        case WALL: drawWall(canvas, x, y); break;
                        case ROCK: drawRock(canvas, x, y); break;
                        default: break;
                    }
                }
                if (position.getX() == column && position.getY() == row) drawPlayer(canvas, x, y);
            }
        }
    }

    private void drawPlayer(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        IsometricAnimation.Pose pose = animation.sample(
                SystemClock.uptimeMillis(), UiKit.isReducedMotion(getContext())
        );
        if (pose.getAction() == IsometricAnimation.Action.WALK) {
            float remaining = 1f - pose.getTravelProgress();
            centerX -= (pose.getFacing().getDeltaX() - pose.getFacing().getDeltaY())
                    * projection.getTileWidth() * 0.5f * remaining;
            groundY -= (pose.getFacing().getDeltaX() + pose.getFacing().getDeltaY())
                    * projection.getTileHeight() * 0.5f * remaining;
        }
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

        IsometricCharacterRenderer.draw(
                getContext(), canvas, paint, appearance,
                centerX, groundY, unit * 1.64f, pose
        );
    }

    private void drawPillar(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        float radius = unit * 0.21f;
        float rise = unit * 0.86f;
        float bevel = unit * 0.11f;
        paint.setColor(Color.argb(108, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - radius * 1.45f, groundY - bevel,
                centerX + radius * 1.45f, groundY + bevel), paint);
        drawPrismFace(canvas, centerX - radius, groundY - bevel, centerX,
                groundY, rise, Color.rgb(129, 114, 90));
        drawPrismFace(canvas, centerX, groundY, centerX + radius,
                groundY - bevel, rise, Color.rgb(78, 75, 69));
        drawPrismCap(canvas, centerX, groundY - rise, radius, bevel,
                Color.rgb(172, 151, 109));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, unit * 0.026f));
        paint.setColor(Color.argb(186, 224, 184, 112));
        canvas.drawLine(centerX - radius, groundY - rise * 0.24f - bevel,
                centerX, groundY - rise * 0.24f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawWall(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        float radius = unit * 0.42f;
        float rise = unit * 0.64f;
        float bevel = unit * 0.18f;
        drawPrismFace(canvas, centerX - radius, groundY - bevel, centerX,
                groundY, rise, Color.rgb(105, 96, 78));
        drawPrismFace(canvas, centerX, groundY, centerX + radius,
                groundY - bevel, rise, Color.rgb(69, 69, 65));
        drawPrismCap(canvas, centerX, groundY - rise, radius, bevel,
                Color.rgb(145, 128, 101));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, unit * 0.022f));
        paint.setColor(Color.argb(115, 48, 44, 39));
        canvas.drawLine(centerX - radius, groundY - rise * 0.45f - bevel,
                centerX, groundY - rise * 0.45f, paint);
        canvas.drawLine(centerX, groundY - rise * 0.45f,
                centerX + radius, groundY - rise * 0.45f - bevel, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawPrismFace(
            Canvas canvas, float startX, float startY,
            float endX, float endY, float rise, int color
    ) {
        path.reset();
        path.moveTo(startX, startY);
        path.lineTo(endX, endY);
        path.lineTo(endX, endY - rise);
        path.lineTo(startX, startY - rise);
        path.close();
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }

    private void drawPrismCap(
            Canvas canvas, float centerX, float groundY,
            float radius, float bevel, int color
    ) {
        path.reset();
        path.moveTo(centerX, groundY - bevel * 2f);
        path.lineTo(centerX + radius, groundY - bevel);
        path.lineTo(centerX, groundY);
        path.lineTo(centerX - radius, groundY - bevel);
        path.close();
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }

    private void drawCampfire(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        Bitmap fire = FantasyArt.sprite(getContext(), FantasyArt.Sprite.CAMPFIRE);
        if (fire != null) {
            float flicker = UiKit.isReducedMotion(getContext())
                    ? 1f : 0.94f + 0.06f * (float) Math.sin(SystemClock.uptimeMillis() / 125.0);
            paint.setColor(Color.WHITE);
            paint.setShader(new RadialGradient(
                    centerX, groundY - unit * 0.30f, unit * 0.76f,
                    new int[]{Color.argb(Math.round(148 * flicker), 255, 187, 76),
                            Color.argb(62, 233, 104, 39), Color.TRANSPARENT},
                    new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP
            ));
            canvas.drawCircle(centerX, groundY - unit * 0.26f, unit * 0.75f, paint);
            paint.setShader(null);
            float width = unit * 1.56f;
            float height = width * fire.getHeight() / fire.getWidth();
            int savedCanvas = canvas.save();
            if (!UiKit.isReducedMotion(getContext())) {
                canvas.scale(1f + (flicker - 1f) * 0.28f,
                        1f + (flicker - 1f) * 0.48f, centerX, groundY);
            }
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            canvas.drawBitmap(fire, null, new RectF(
                    centerX - width * 0.5f, groundY - height,
                    centerX + width * 0.5f, groundY
            ), paint);
            canvas.restoreToCount(savedCanvas);
            return;
        }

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
        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.LANDMARKS);
        if (atlas == null) return;
        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.landmark(
                IsometricSpriteAtlas.Landmark.RUIN
        );
        Rect source = sourceBounds(atlas, tile);
        float width = unit * 2.10f;
        float height = width * source.height() / source.width();
        paint.setColor(Color.WHITE);
        paint.setAlpha(255);
        canvas.drawBitmap(atlas, source, new RectF(
                centerX - width * 0.50f, groundY - height,
                centerX + width * 0.50f, groundY
        ), paint);
    }

    private void drawTree(Canvas canvas, float centerX, float groundY, int column, int row) {
        float unit = projection.getTileWidth();
        paint.setColor(Color.argb(105, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - unit * 0.30f, groundY - unit * 0.06f,
                centerX + unit * 0.30f, groundY + unit * 0.14f), paint);
        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.FOLIAGE);
        if (atlas == null) return;
        IsometricSpriteAtlas.Foliage variety = (column + row) % 3 == 0
                ? IsometricSpriteAtlas.Foliage.WILLOW
                : (column + row) % 2 == 0
                ? IsometricSpriteAtlas.Foliage.OAK : IsometricSpriteAtlas.Foliage.PINE;
        Rect source = sourceBounds(atlas, IsometricSpriteAtlas.foliage(variety));
        float height = unit * 1.75f;
        float width = height * source.width() / source.height();
        paint.setColor(Color.WHITE);
        paint.setAlpha(IsometricTerrainVisuals.foliageOpacity(true));
        canvas.drawBitmap(atlas, source, new RectF(
                centerX - width * 0.50f, groundY - height,
                centerX + width * 0.50f, groundY
        ), paint);
    }

    private void drawRock(Canvas canvas, float centerX, float groundY) {
        float unit = projection.getTileWidth();
        paint.setColor(Color.argb(96, 0, 0, 0));
        canvas.drawOval(new RectF(centerX - unit * 0.39f, groundY - unit * 0.06f,
                centerX + unit * 0.39f, groundY + unit * 0.12f), paint);
        Bitmap atlas = FantasyArt.sprite(getContext(), FantasyArt.Sprite.FOLIAGE);
        if (atlas == null) return;
        Rect source = sourceBounds(
                atlas, IsometricSpriteAtlas.foliage(IsometricSpriteAtlas.Foliage.ROCKS)
        );
        float width = unit * 1.18f;
        float height = width * source.height() / source.width();
        paint.setColor(Color.WHITE);
        paint.setAlpha(255);
        canvas.drawBitmap(atlas, source, new RectF(
                centerX - width * 0.5f, groundY - height,
                centerX + width * 0.5f, groundY
        ), paint);
    }

    private Rect sourceBounds(Bitmap atlas, IsometricSpriteAtlas.Tile tile) {
        return new Rect(
                tile.left(atlas.getWidth()), tile.top(atlas.getHeight()),
                tile.right(atlas.getWidth()), tile.bottom(atlas.getHeight())
        );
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
                "Cena isométrica 2.5D animada do acampamento com terreno texturizado e fogueira detalhada. "
                        + "Árvores visíveis, fogueira, pilares, "
                        + "paredes, ruínas e rochas são obstáculos sólidos. "
                        + "Personagem na posição "
                        + (position.getX() + 1) + ", " + (position.getY() + 1)
                        + ". Aparência " + appearance.getBodyType()
                        + ", pele " + appearance.getSkinTone()
                        + ", cabelo " + appearance.getHairStyle()
                        + ". Use os quatro botões de movimento abaixo."
        );
    }
}
