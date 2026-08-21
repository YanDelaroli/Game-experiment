package com.yandelaroli.rpgsolo.feature.combat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import com.yandelaroli.rpgsolo.core.combat.CombatEngine;
import com.yandelaroli.rpgsolo.core.combat.CombatStatusType;
import com.yandelaroli.rpgsolo.core.combat.CombatTeam;
import com.yandelaroli.rpgsolo.core.combat.CombatUnit;
import com.yandelaroli.rpgsolo.core.combat.GridPosition;
import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.IsometricAnimation;
import com.yandelaroli.rpgsolo.core.media.IsometricCell;
import com.yandelaroli.rpgsolo.core.media.IsometricCharacterRenderer;
import com.yandelaroli.rpgsolo.core.media.IsometricProjection;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class CombatCanvasView extends View {
    public interface CellListener {
        void onCellSelected(GridPosition position);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path diamond = new Path();
    private final IsometricAnimation playerAnimation = new IsometricAnimation();
    private final CellListener listener;
    private final Appearance appearance;
    private CombatEngine engine;
    private String selectedUnitId;
    private IsometricProjection projection;
    private long feedbackUntil;
    private boolean positiveFeedback;

    public CombatCanvasView(
            Context context,
            CombatEngine engine,
            Appearance appearance,
            CellListener listener
    ) {
        super(context);
        this.engine = engine;
        this.appearance = appearance;
        this.listener = listener;
        setClickable(true);
        setFocusable(true);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        updateContentDescription();
    }

    public void setEngine(CombatEngine engine) {
        this.engine = engine;
        updateContentDescription();
        invalidate();
    }

    public void setSelectedUnitId(String selectedUnitId) {
        this.selectedUnitId = selectedUnitId;
        updateContentDescription();
        invalidate();
    }

    public void showActionFeedback(boolean accepted) {
        positiveFeedback = accepted;
        feedbackUntil = SystemClock.uptimeMillis() + (UiKit.isReducedMotion(getContext()) ? 1L : 360L);
        invalidate();
    }

    public void animateMovement(int deltaX, int deltaY, boolean accepted) {
        long now = SystemClock.uptimeMillis();
        if (accepted) playerAnimation.walk(deltaX, deltaY, now);
        else playerAnimation.block(deltaX, deltaY, now);
        invalidate();
    }

    public void animateAttack(boolean accepted) {
        long now = SystemClock.uptimeMillis();
        if (accepted) playerAnimation.attack(now);
        else playerAnimation.hurt(now);
        invalidate();
    }

    public void animateDamage() {
        playerAnimation.hurt(SystemClock.uptimeMillis());
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(
                resolveSize(UiKit.dp(getContext(), 360), widthMeasureSpec),
                resolveSize(UiKit.dp(getContext(), 310), heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawBackdrop(canvas);
        projection = IsometricProjection.fit(
                engine.getGridWidth(),
                engine.getGridHeight(),
                getWidth(),
                getHeight() - UiKit.dp(getContext(), 18),
                UiKit.dp(getContext(), 62)
        );
        drawFloor(canvas);
        drawSelection(canvas);
        drawUnits(canvas);
        drawFeedback(canvas);

        if (!UiKit.isReducedMotion(getContext())
                && (selectedUnitId != null || SystemClock.uptimeMillis() < feedbackUntil
                || playerAnimation.isActive(SystemClock.uptimeMillis()))) {
            postInvalidateOnAnimation();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP) return true;
        performClick();
        if (projection == null) return true;
        IsometricCell cell = projection.cellAt(event.getX(), event.getY()).orElse(null);
        if (cell != null) listener.onCellSelected(new GridPosition(cell.getColumn(), cell.getRow()));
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
                Color.rgb(22, 28, 35),
                Color.rgb(8, 12, 17),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), paint);
        paint.setShader(null);

        paint.setColor(Color.argb(45, 211, 153, 62));
        canvas.drawOval(new RectF(
                -getWidth() * 0.2f, -getHeight() * 0.35f,
                getWidth() * 0.72f, getHeight() * 0.42f
        ), paint);
    }

    private void drawFloor(Canvas canvas) {
        for (int depth = 0; depth <= engine.getGridWidth() + engine.getGridHeight() - 2; depth++) {
            for (int row = 0; row < engine.getGridHeight(); row++) {
                int column = depth - row;
                if (column < 0 || column >= engine.getGridWidth()) continue;
                float centerX = projection.centerX(column, row);
                float centerY = projection.centerY(column, row);
                diamond(centerX, centerY);

                boolean alternate = (column + row) % 2 == 0;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(alternate ? Color.rgb(72, 65, 56) : Color.rgb(62, 57, 52));
                canvas.drawPath(diamond, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 1)));
                paint.setColor(Color.argb(58, 238, 221, 185));
                canvas.drawPath(diamond, paint);

                if ((column * 17 + row * 29) % 5 == 0) {
                    paint.setStrokeWidth(Math.max(1f, projection.getTileHeight() * 0.06f));
                    paint.setColor(Color.argb(48, 20, 17, 14));
                    canvas.drawLine(
                            centerX - projection.getTileWidth() * 0.15f,
                            centerY,
                            centerX + projection.getTileWidth() * 0.08f,
                            centerY + projection.getTileHeight() * 0.14f,
                            paint
                    );
                }
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSelection(Canvas canvas) {
        if (selectedUnitId == null) return;
        CombatUnit selected = engine.findUnit(selectedUnitId).orElse(null);
        if (selected == null || !selected.isAlive()) return;
        float centerX = projection.centerX(selected.getPosition().getX(), selected.getPosition().getY());
        float centerY = projection.centerY(selected.getPosition().getX(), selected.getPosition().getY());
        diamond(centerX, centerY);
        float pulse = UiKit.isReducedMotion(getContext())
                ? 1f
                : 0.78f + 0.22f * (float) Math.sin(SystemClock.uptimeMillis() / 180.0);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(Math.round(52 * pulse), 237, 180, 79));
        canvas.drawPath(diamond, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, projection.getTileHeight() * 0.10f));
        paint.setColor(UiKit.primaryColor(getContext()));
        canvas.drawPath(diamond, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawUnits(Canvas canvas) {
        List<CombatUnit> units = new ArrayList<>();
        for (CombatUnit unit : engine.getUnits()) if (unit.isAlive()) units.add(unit);
        units.sort(Comparator
                .comparingInt((CombatUnit unit) -> unit.getPosition().getX() + unit.getPosition().getY())
                .thenComparingInt(unit -> unit.getPosition().getY()));
        for (CombatUnit unit : units) drawUnit(canvas, unit);
    }

    private void drawUnit(Canvas canvas, CombatUnit unit) {
        int column = unit.getPosition().getX();
        int row = unit.getPosition().getY();
        float centerX = projection.centerX(column, row);
        float groundY = projection.centerY(column, row) + projection.getTileHeight() * 0.17f;
        float tileWidth = projection.getTileWidth();
        IsometricAnimation.Pose playerPose = playerAnimation.sample(
                SystemClock.uptimeMillis(), UiKit.isReducedMotion(getContext())
        );
        if (unit.getTeam() == CombatTeam.PLAYER
                && playerPose.getAction() == IsometricAnimation.Action.WALK) {
            float remaining = 1f - playerPose.getTravelProgress();
            centerX -= (playerPose.getFacing().getDeltaX() - playerPose.getFacing().getDeltaY())
                    * tileWidth * 0.5f * remaining;
            groundY -= (playerPose.getFacing().getDeltaX() + playerPose.getFacing().getDeltaY())
                    * projection.getTileHeight() * 0.5f * remaining;
        }

        paint.setColor(Color.argb(105, 0, 0, 0));
        canvas.drawOval(new RectF(
                centerX - tileWidth * 0.37f,
                groundY - projection.getTileHeight() * 0.16f,
                centerX + tileWidth * 0.37f,
                groundY + projection.getTileHeight() * 0.23f
        ), paint);

        RectF destination;
        if (unit.getTeam() == CombatTeam.PLAYER) {
            destination = IsometricCharacterRenderer.draw(
                    getContext(), canvas, paint, appearance,
                    centerX, groundY, tileWidth * 1.68f, playerPose
            );
        } else {
            FantasyArt.Sprite spriteType = spriteFor(unit);
            Bitmap sprite = FantasyArt.sprite(getContext(), spriteType);
            destination = spriteBounds(sprite, spriteType, centerX, groundY);
            if (sprite != null) {
                paint.setAlpha(244);
                canvas.drawBitmap(sprite, null, destination, paint);
                paint.setAlpha(255);
            } else {
                drawFallbackUnit(canvas, unit, centerX, groundY, tileWidth);
            }
        }

        drawHealth(canvas, unit, destination);
        drawStatuses(canvas, unit, centerX, groundY);
    }

    private RectF spriteBounds(
            Bitmap sprite,
            FantasyArt.Sprite spriteType,
            float centerX,
            float groundY
    ) {
        float tileWidth = projection.getTileWidth();
        float maxWidth = spriteType == FantasyArt.Sprite.MIREFANG ? tileWidth * 1.72f : tileWidth * 1.24f;
        float maxHeight = spriteType == FantasyArt.Sprite.MIREFANG ? tileWidth * 1.02f : tileWidth * 1.82f;
        float ratio = sprite == null || sprite.getHeight() == 0
                ? 0.72f
                : sprite.getWidth() / (float) sprite.getHeight();
        float height = Math.min(maxHeight, maxWidth / Math.max(0.1f, ratio));
        float width = height * ratio;
        if (width > maxWidth) {
            width = maxWidth;
            height = width / Math.max(0.1f, ratio);
        }
        return new RectF(centerX - width * 0.5f, groundY - height, centerX + width * 0.5f, groundY);
    }

    private void drawHealth(Canvas canvas, CombatUnit unit, RectF spriteBounds) {
        float width = Math.max(projection.getTileWidth() * 0.70f, spriteBounds.width() * 0.82f);
        float left = spriteBounds.centerX() - width * 0.5f;
        float top = Math.max(UiKit.dp(getContext(), 5), spriteBounds.top - UiKit.dp(getContext(), 7));
        float height = Math.max(4f, projection.getTileHeight() * 0.14f);
        paint.setColor(Color.rgb(47, 28, 28));
        canvas.drawRoundRect(new RectF(left, top, left + width, top + height), height, height, paint);
        float ratio = unit.getHealth() / (float) unit.getMaxHealth();
        paint.setColor(unit.getTeam() == CombatTeam.PLAYER
                ? UiKit.successColor(getContext()) : Color.rgb(201, 73, 67));
        canvas.drawRoundRect(new RectF(left, top, left + width * ratio, top + height), height, height, paint);
    }

    private void drawStatuses(Canvas canvas, CombatUnit unit, float centerX, float groundY) {
        int index = 0;
        float badge = Math.max(UiKit.dp(getContext(), 11), projection.getTileHeight() * 0.50f);
        for (Map.Entry<CombatStatusType, Integer> entry : unit.getStatuses().entrySet()) {
            float x = centerX + (index - (unit.getStatuses().size() - 1) * 0.5f) * badge * 1.15f;
            float y = groundY + badge * 0.70f;
            paint.setColor(statusColor(entry.getKey()));
            canvas.drawCircle(x, y, badge * 0.50f, paint);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(badge * 0.70f);
            paint.setFakeBoldText(true);
            canvas.drawText(statusLetter(entry.getKey()), x, y + badge * 0.25f, paint);
            paint.setFakeBoldText(false);
            index++;
        }
    }

    private void drawFeedback(Canvas canvas) {
        long remaining = feedbackUntil - SystemClock.uptimeMillis();
        if (remaining <= 0L || UiKit.isReducedMotion(getContext())) return;
        float progress = remaining / 360f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(UiKit.dp(getContext(), 3));
        paint.setColor(positiveFeedback
                ? Color.argb(Math.round(110 * progress), 235, 181, 78)
                : Color.argb(Math.round(125 * progress), 214, 78, 72));
        float inset = UiKit.dp(getContext(), 5) + (1f - progress) * UiKit.dp(getContext(), 12);
        canvas.drawRoundRect(new RectF(inset, inset, getWidth() - inset, getHeight() - inset),
                UiKit.dp(getContext(), 12), UiKit.dp(getContext(), 12), paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawFallbackUnit(Canvas canvas, CombatUnit unit, float centerX, float groundY, float size) {
        paint.setColor(unit.getTeam() == CombatTeam.PLAYER
                ? Color.rgb(57, 126, 176) : enemyColor(unit));
        canvas.drawCircle(centerX, groundY - size * 0.32f, size * 0.28f, paint);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size * 0.22f);
        paint.setFakeBoldText(true);
        paint.setColor(Color.WHITE);
        canvas.drawText(initials(unit.getName()), centerX, groundY - size * 0.24f, paint);
        paint.setFakeBoldText(false);
    }

    private FantasyArt.Sprite spriteFor(CombatUnit unit) {
        if (unit.getTeam() == CombatTeam.PLAYER) return FantasyArt.Sprite.ADVENTURER;
        return unit.getId().contains("mire") ? FantasyArt.Sprite.MIREFANG : FantasyArt.Sprite.RAIDER;
    }

    private int enemyColor(CombatUnit unit) {
        return unit.getId().contains("mire")
                ? Color.rgb(92, 139, 77)
                : Color.rgb(154, 65, 58);
    }

    private int statusColor(CombatStatusType status) {
        switch (status) {
            case BLEEDING: return Color.rgb(184, 45, 49);
            case POISONED: return Color.rgb(102, 139, 49);
            case STUNNED:
            default: return Color.rgb(177, 137, 44);
        }
    }

    private String statusLetter(CombatStatusType status) {
        switch (status) {
            case BLEEDING: return "S";
            case POISONED: return "V";
            case STUNNED:
            default: return "A";
        }
    }

    private String initials(String name) {
        String[] words = name.trim().split("\\s+");
        if (words.length == 1) return words[0].substring(0, 1).toUpperCase();
        return (words[0].substring(0, 1) + words[words.length - 1].substring(0, 1)).toUpperCase();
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
        StringBuilder description = new StringBuilder(
                "Arena isométrica 2.5D animada. Rodada " + engine.getRound() + ", "
                        + engine.getPhase().getDisplayName() + ". "
        );
        for (CombatUnit unit : engine.getUnits()) {
            if (!unit.isAlive()) continue;
            description.append(unit.getName())
                    .append(" na posição ")
                    .append(unit.getPosition().getX() + 1)
                    .append(", ")
                    .append(unit.getPosition().getY() + 1)
                    .append(", vida ")
                    .append(unit.getHealth())
                    .append(" de ")
                    .append(unit.getMaxHealth());
            if (unit.getId().equals(selectedUnitId)) description.append(", selecionado");
            description.append(". ");
        }
        description.append("Toque em um inimigo ou use os botões abaixo.");
        setContentDescription(description.toString());
    }
}
