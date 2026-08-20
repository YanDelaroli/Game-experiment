package com.yandelaroli.rpgsolo.feature.combat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import com.yandelaroli.rpgsolo.core.combat.CombatEngine;
import com.yandelaroli.rpgsolo.core.combat.CombatStatusType;
import com.yandelaroli.rpgsolo.core.combat.CombatTeam;
import com.yandelaroli.rpgsolo.core.combat.CombatUnit;
import com.yandelaroli.rpgsolo.core.combat.GridPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.Map;

public final class CombatCanvasView extends View {
    public interface CellListener {
        void onCellSelected(GridPosition position);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final CellListener listener;
    private CombatEngine engine;
    private String selectedUnitId;

    public CombatCanvasView(Context context, CombatEngine engine, CellListener listener) {
        super(context);
        this.engine = engine;
        this.listener = listener;
        setClickable(true);
        setFocusable(true);
        setBackgroundColor(UiKit.backgroundColor(context));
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
        float cellWidth = getWidth() / (float) engine.getGridWidth();
        float cellHeight = getHeight() / (float) engine.getGridHeight();

        drawFloor(canvas, cellWidth, cellHeight);
        drawGrid(canvas, cellWidth, cellHeight);
        for (CombatUnit unit : engine.getUnits()) {
            if (unit.isAlive()) drawUnit(canvas, unit, cellWidth, cellHeight);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP) return true;
        performClick();
        int column = Math.min(engine.getGridWidth() - 1,
                Math.max(0, (int) (event.getX() / Math.max(1f, getWidth() / (float) engine.getGridWidth()))));
        int row = Math.min(engine.getGridHeight() - 1,
                Math.max(0, (int) (event.getY() / Math.max(1f, getHeight() / (float) engine.getGridHeight()))));
        listener.onCellSelected(new GridPosition(column, row));
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void drawFloor(Canvas canvas, float cellWidth, float cellHeight) {
        for (int row = 0; row < engine.getGridHeight(); row++) {
            for (int column = 0; column < engine.getGridWidth(); column++) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor((row + column) % 2 == 0
                        ? Color.rgb(65, 57, 49)
                        : Color.rgb(57, 51, 46));
                canvas.drawRect(
                        column * cellWidth,
                        row * cellHeight,
                        (column + 1) * cellWidth,
                        (row + 1) * cellHeight,
                        paint
                );
            }
        }
    }

    private void drawGrid(Canvas canvas, float cellWidth, float cellHeight) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 1)));
        paint.setColor(Color.argb(55, 255, 255, 255));
        for (int column = 0; column <= engine.getGridWidth(); column++) {
            canvas.drawLine(column * cellWidth, 0, column * cellWidth, getHeight(), paint);
        }
        for (int row = 0; row <= engine.getGridHeight(); row++) {
            canvas.drawLine(0, row * cellHeight, getWidth(), row * cellHeight, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawUnit(Canvas canvas, CombatUnit unit, float cellWidth, float cellHeight) {
        float left = unit.getPosition().getX() * cellWidth;
        float top = unit.getPosition().getY() * cellHeight;
        float centerX = left + cellWidth * 0.5f;
        float centerY = top + cellHeight * 0.55f;
        float size = Math.min(cellWidth, cellHeight);

        if (unit.getId().equals(selectedUnitId)) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(3f, size * 0.07f));
            paint.setColor(UiKit.primaryColor(getContext()));
            canvas.drawRoundRect(
                    new RectF(left + 3f, top + 3f, left + cellWidth - 3f, top + cellHeight - 3f),
                    size * 0.12f,
                    size * 0.12f,
                    paint
            );
            paint.setStyle(Paint.Style.FILL);
        }

        paint.setColor(Color.argb(90, 0, 0, 0));
        canvas.drawOval(
                new RectF(centerX - size * 0.28f, centerY + size * 0.22f,
                        centerX + size * 0.28f, centerY + size * 0.38f),
                paint
        );

        paint.setColor(unit.getTeam() == CombatTeam.PLAYER
                ? Color.rgb(57, 126, 176)
                : enemyColor(unit));
        canvas.drawCircle(centerX, centerY, size * 0.30f, paint);

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size * 0.25f);
        paint.setFakeBoldText(true);
        paint.setColor(Color.WHITE);
        canvas.drawText(initials(unit.getName()), centerX, centerY + size * 0.09f, paint);
        paint.setFakeBoldText(false);

        float barLeft = left + cellWidth * 0.12f;
        float barRight = left + cellWidth * 0.88f;
        float barTop = top + cellHeight * 0.10f;
        float barHeight = Math.max(4f, cellHeight * 0.07f);
        paint.setColor(Color.rgb(47, 28, 28));
        canvas.drawRoundRect(new RectF(barLeft, barTop, barRight, barTop + barHeight), barHeight, barHeight, paint);
        float healthRatio = unit.getHealth() / (float) unit.getMaxHealth();
        paint.setColor(
                unit.getTeam() == CombatTeam.PLAYER
                        ? UiKit.successColor(getContext())
                        : Color.rgb(201, 73, 67)
        );
        canvas.drawRoundRect(
                new RectF(barLeft, barTop, barLeft + (barRight - barLeft) * healthRatio, barTop + barHeight),
                barHeight,
                barHeight,
                paint
        );

        drawStatuses(canvas, unit, left, top, cellWidth, cellHeight);
    }

    private void drawStatuses(
            Canvas canvas,
            CombatUnit unit,
            float left,
            float top,
            float cellWidth,
            float cellHeight
    ) {
        int index = 0;
        float badgeSize = Math.min(cellWidth, cellHeight) * 0.17f;
        for (Map.Entry<CombatStatusType, Integer> entry : unit.getStatuses().entrySet()) {
            float centerX = left + cellWidth * 0.18f + index * badgeSize * 1.25f;
            float centerY = top + cellHeight * 0.86f;
            paint.setColor(statusColor(entry.getKey()));
            canvas.drawCircle(centerX, centerY, badgeSize * 0.52f, paint);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(badgeSize * 0.65f);
            paint.setFakeBoldText(true);
            canvas.drawText(statusLetter(entry.getKey()), centerX, centerY + badgeSize * 0.23f, paint);
            paint.setFakeBoldText(false);
            index++;
        }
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

    private void updateContentDescription() {
        StringBuilder description = new StringBuilder(
                "Arena de combate em grade. Rodada " + engine.getRound() + ", "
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
