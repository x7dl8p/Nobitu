package com.github.callrecorder.ui.dashboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.google.android.material.color.MaterialColors;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class HeatmapView extends View {

    public interface OnDayClickListener {
        void onDayClick(long dayStart, int count);
    }

    private static final int ROWS = 7;
    private static final float CELL_GAP_DP = 3f;
    private static final float CORNER_DP = 3f;
    private static final float LABEL_DP = 14f;

    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final Map<Long, Integer> counts = new HashMap<>();
    private OnDayClickListener listener;

    private int columns = 17;
    private int maxCount = 1;
    private float cellSize;
    private long firstDay;

    private int emptyColor;
    private int accentColor;
    private int labelColor;

    public HeatmapView(Context context) {
        this(context, null);
    }

    public HeatmapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        resolveColors();
        labelPaint.setTextSize(dp(9f));
        labelPaint.setColor(labelColor);
    }

    private void resolveColors() {
        emptyColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHighest, Color.LTGRAY);
        accentColor = MaterialColors.getColor(this,
                androidx.appcompat.R.attr.colorPrimary, Color.GREEN);
        labelColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurfaceVariant, Color.GRAY);
    }

    public void setData(Map<Long, Integer> dayCounts) {
        counts.clear();
        if (dayCounts != null) {
            counts.putAll(dayCounts);
        }
        maxCount = 1;
        for (Integer value : counts.values()) {
            if (value != null && value > maxCount) {
                maxCount = value;
            }
        }
        requestLayout();
        invalidate();
    }

    public void setOnDayClickListener(OnDayClickListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        float gap = dp(CELL_GAP_DP);
        cellSize = (width - gap * (columns - 1)) / columns;
        int height = Math.round(ROWS * cellSize + (ROWS - 1) * gap + dp(LABEL_DP));
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float gap = dp(CELL_GAP_DP);
        float corner = dp(CORNER_DP);
        float top = dp(LABEL_DP);

        firstDay = startOfGrid();

        Calendar calendar = Calendar.getInstance();
        int lastMonth = -1;

        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < ROWS; row++) {
                long day = firstDay + (long) (column * ROWS + row) * DAY_MS;
                if (day > startOfDay(System.currentTimeMillis())) {
                    continue;
                }

                Integer value = counts.get(day);
                int count = value == null ? 0 : value;
                cellPaint.setColor(colorFor(count));

                float left = column * (cellSize + gap);
                float cellTop = top + row * (cellSize + gap);
                rect.set(left, cellTop, left + cellSize, cellTop + cellSize);
                canvas.drawRoundRect(rect, corner, corner, cellPaint);

                if (row == 0) {
                    calendar.setTimeInMillis(day);
                    int month = calendar.get(Calendar.MONTH);
                    if (month != lastMonth) {
                        lastMonth = month;
                        canvas.drawText(MONTHS[month], left, dp(9f), labelPaint);
                    }
                }
            }
        }
    }

    private int colorFor(int count) {
        if (count <= 0) {
            return emptyColor;
        }
        float ratio = Math.min(1f, (float) count / maxCount);
        int alpha = Math.round(70 + ratio * 185);
        return (alpha << 24) | (accentColor & 0x00FFFFFF);
    }

    private long startOfGrid() {
        long today = startOfDay(System.currentTimeMillis());
        return today - (long) (columns * ROWS - 1) * DAY_MS;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP || listener == null) {
            return super.onTouchEvent(event);
        }
        float gap = dp(CELL_GAP_DP);
        int column = (int) (event.getX() / (cellSize + gap));
        int row = (int) ((event.getY() - dp(LABEL_DP)) / (cellSize + gap));
        if (column < 0 || column >= columns || row < 0 || row >= ROWS) {
            return true;
        }
        long day = firstDay + (long) (column * ROWS + row) * DAY_MS;
        if (day > startOfDay(System.currentTimeMillis())) {
            return true;
        }
        Integer value = counts.get(day);
        listener.onDayClick(day, value == null ? 0 : value);
        performClick();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    public static long startOfDay(long timeMs) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMs);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
