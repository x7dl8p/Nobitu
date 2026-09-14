package com.github.callrecorder.ui.recordings;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

import com.github.callrecorder.R;
import com.github.callrecorder.databinding.DialogDateRangePickerBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.color.MaterialColors;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

@SuppressLint("SetTextI18n")
public class DateRangePickerBottomSheet extends BottomSheetDialogFragment {

    public interface OnRangeSelectedListener {
        void onRangeSelected(@Nullable Long fromDayStart, @Nullable Long toDayStart);
    }

    private static final String[] WEEKDAYS = {"S", "M", "T", "W", "T", "F", "S"};
    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private static final int STEP_FROM = 0, STEP_TO = 1;
    private static final int GRAIN_DAY = 0, GRAIN_MONTH = 1, GRAIN_YEAR = 2;

    private DialogDateRangePickerBinding binding;
    private OnRangeSelectedListener listener;

    private final TreeSet<Long> availableDays = new TreeSet<>();
    private int step = STEP_FROM;
    private int grain = GRAIN_DAY;

    private final Calendar shown = Calendar.getInstance();
    private long fromDay;
    private long toDay;

    private int colorPrimary, colorOnPrimary, colorOnSurface, colorOnSurfaceVariant, colorOutline;

    public static DateRangePickerBottomSheet newInstance(Set<Long> days,
                                                         @Nullable Long from, @Nullable Long to) {
        DateRangePickerBottomSheet sheet = new DateRangePickerBottomSheet();
        sheet.availableDays.addAll(days);
        long today = startOfDay(System.currentTimeMillis());
        sheet.fromDay = from != null ? from : (days.isEmpty() ? today : sheet.availableDays.last());
        sheet.toDay = to != null ? to : sheet.fromDay;
        return sheet;
    }

    public void setOnRangeSelectedListener(OnRangeSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogDateRangePickerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        colorPrimary = MaterialColors.getColor(view, androidx.appcompat.R.attr.colorPrimary);
        colorOnPrimary = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnPrimary);
        colorOnSurface = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurface);
        colorOnSurfaceVariant = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurfaceVariant);
        colorOutline = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOutline);

        shown.setTimeInMillis(fromDay);
        shown.set(Calendar.DAY_OF_MONTH, 1);

        buildSegments();
        buildWeekdayRow();

        binding.monthPrev.setOnClickListener(v -> stepMonth(-1));
        binding.monthNext.setOnClickListener(v -> stepMonth(1));
        binding.monthTrigger.setOnClickListener(v ->
                setGrain(grain == GRAIN_DAY ? GRAIN_MONTH : GRAIN_DAY));

        binding.btnSecondary.setOnClickListener(v -> {
            if (step == STEP_FROM) {
                deliver(null, null);
            } else {
                step = STEP_FROM;
                render();
            }
        });
        binding.btnPrimary.setOnClickListener(v -> {
            if (step == STEP_FROM) {
                if (toDay < fromDay) toDay = fromDay;
                step = STEP_TO;
                shown.setTimeInMillis(toDay);
                shown.set(Calendar.DAY_OF_MONTH, 1);
                render();
            } else {
                deliver(fromDay, toDay);
            }
        });

        render();
    }

    // ─── Chrome ─────────────────────────────────────────────────────────────

    private void buildSegments() {
        String[] labels = {"Day", "Month", "Year"};
        binding.segmentedRow.removeAllViews();
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView tv = new TextView(requireContext());
            tv.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tv.setText(labels[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(12.5f);
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
            tv.setPadding(0, dp(7), 0, dp(7));
            tv.setOnClickListener(v -> setGrain(index));
            binding.segmentedRow.addView(tv);
        }
    }

    private void buildWeekdayRow() {
        binding.weekdayRow.removeAllViews();
        for (String d : WEEKDAYS) {
            TextView tv = new TextView(requireContext());
            tv.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tv.setText(d);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(11.5f);
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
            tv.setTextColor(colorOutline);
            binding.weekdayRow.addView(tv);
        }
    }

    private void setGrain(int newGrain) {
        grain = newGrain;
        render();
    }

    private void stepMonth(int delta) {
        Calendar next = (Calendar) shown.clone();
        next.add(Calendar.MONTH, delta);
        if (step == STEP_TO && endOfMonth(next) < fromDay) return;
        shown.setTimeInMillis(next.getTimeInMillis());
        render();
    }

    // ─── Render ─────────────────────────────────────────────────────────────

    private void render() {
        boolean isFrom = step == STEP_FROM;

        binding.sheetTitle.setText(isFrom ? "From date" : "To date");
        binding.sheetCount.setText(isFrom ? "" : "(" + daysInRange() + ")");
        binding.sheetBadge.setText(isFrom
                ? label(fromDay)
                : label(fromDay) + "  –  " + label(toDay));

        binding.btnSecondary.setText(isFrom ? "Show all dates" : "Back");
        binding.btnPrimary.setText(isFrom ? "Next" : "Apply filter");

        for (int i = 0; i < binding.segmentedRow.getChildCount(); i++) {
            TextView tv = (TextView) binding.segmentedRow.getChildAt(i);
            boolean active = i == grain;
            tv.setBackgroundResource(active ? R.drawable.bg_segment_active : 0);
            tv.setTextColor(active
                    ? MaterialColors.getColor(tv, com.google.android.material.R.attr.colorOnPrimaryContainer)
                    : colorOnSurfaceVariant);
        }

        binding.monthTrigger.setText(
                new SimpleDateFormat("MMMM yyyy", Locale.US).format(shown.getTime()));

        boolean dayMode = grain == GRAIN_DAY;
        binding.dayView.setVisibility(dayMode ? View.VISIBLE : View.GONE);
        binding.fastGrid.setVisibility(dayMode ? View.GONE : View.VISIBLE);
        binding.monthPrev.setVisibility(dayMode ? View.VISIBLE : View.INVISIBLE);
        binding.monthNext.setVisibility(dayMode ? View.VISIBLE : View.INVISIBLE);

        if (dayMode) {
            renderDays();
        } else if (grain == GRAIN_MONTH) {
            renderMonths();
        } else {
            renderYears();
        }
    }

    private void renderDays() {
        binding.dayGrid.removeAllViews();

        Calendar cursor = (Calendar) shown.clone();
        cursor.set(Calendar.DAY_OF_MONTH, 1);
        int lead = cursor.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;

        Calendar lead1 = (Calendar) cursor.clone();
        lead1.add(Calendar.MONTH, -1);
        int prevMax = lead1.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int i = lead; i > 0; i--) {
            binding.dayGrid.addView(adjacentCell(prevMax - i + 1));
        }

        int max = cursor.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int d = 1; d <= max; d++) {
            cursor.set(Calendar.DAY_OF_MONTH, d);
            binding.dayGrid.addView(dayCell(d, startOfDay(cursor.getTimeInMillis())));
        }
    }

    private View adjacentCell(int dayNumber) {
        View cell = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_day_cell, binding.dayGrid, false);
        applyGridParams(cell);
        TextView number = cell.findViewById(R.id.day_number);
        number.setText(String.valueOf(dayNumber));
        number.setTextColor(ColorUtils.setAlphaComponent(colorOnSurface, 45));
        return cell;
    }

    private View dayCell(int dayNumber, long dayStart) {
        View cell = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_day_cell, binding.dayGrid, false);
        applyGridParams(cell);

        TextView number = cell.findViewById(R.id.day_number);
        View dot = cell.findViewById(R.id.day_dot);
        View circle = cell.findViewById(R.id.day_circle);
        View strip = cell.findViewById(R.id.day_range_strip);
        number.setText(String.valueOf(dayNumber));

        boolean hasCalls = availableDays.contains(dayStart);
        boolean blocked = step == STEP_TO && dayStart < fromDay;

        boolean isStart = dayStart == fromDay;
        boolean isEnd = step == STEP_TO && dayStart == toDay;
        boolean inside = step == STEP_TO && dayStart > fromDay && dayStart < toDay;
        boolean spansRange = step == STEP_TO && toDay > fromDay;
        boolean endpoint = step == STEP_FROM ? isStart : (isStart || isEnd);

        if (endpoint && !spansRange) {
            circle.setVisibility(View.VISIBLE);
            circle.setBackgroundTintList(ColorStateList.valueOf(colorPrimary));
        } else if (endpoint) {
            strip.setVisibility(View.VISIBLE);
            strip.setBackgroundResource(isStart ? R.drawable.bg_day_left : R.drawable.bg_day_right);
            strip.setBackgroundTintList(ColorStateList.valueOf(colorPrimary));
        } else if (inside) {
            strip.setVisibility(View.VISIBLE);
            strip.setBackgroundResource(R.drawable.bg_day_square);
            strip.setBackgroundTintList(ColorStateList.valueOf(
                    ColorUtils.setAlphaComponent(colorPrimary, 56)));
        } else if (dayStart == startOfDay(System.currentTimeMillis())) {
            circle.setVisibility(View.VISIBLE);
            circle.setBackgroundResource(R.drawable.bg_day_ring);
            circle.setBackgroundTintList(null);
        }

        int textColor = endpoint ? colorOnPrimary
                : blocked ? ColorUtils.setAlphaComponent(colorOnSurface, 45)
                : colorOnSurface;
        number.setTextColor(textColor);
        number.setTypeface(null, endpoint ? android.graphics.Typeface.BOLD
                : android.graphics.Typeface.NORMAL);

        if (hasCalls) {
            dot.setVisibility(View.VISIBLE);
            dot.setBackgroundTintList(ColorStateList.valueOf(
                    endpoint ? colorOnPrimary : colorPrimary));
        }

        if (!blocked) {
            cell.setOnClickListener(v -> {
                if (step == STEP_FROM) {
                    fromDay = dayStart;
                    if (toDay < fromDay) toDay = fromDay;
                } else {
                    toDay = dayStart;
                }
                render();
            });
        }
        return cell;
    }

    private void renderMonths() {
        binding.fastGrid.removeAllViews();
        binding.fastGrid.setColumnCount(3);
        int year = shown.get(Calendar.YEAR);

        for (int m = 0; m < 12; m++) {
            final int month = m;
            Calendar probe = Calendar.getInstance();
            probe.set(year, m, 1, 0, 0, 0);
            boolean blocked = step == STEP_TO && endOfMonth(probe) < fromDay;
            boolean active = shown.get(Calendar.MONTH) == m;

            binding.fastGrid.addView(fastCell(MONTHS[m], active, blocked, () -> {
                shown.set(Calendar.DAY_OF_MONTH, 1);
                shown.set(Calendar.MONTH, month);
                grain = GRAIN_DAY;
                render();
            }));
        }
    }

    private void renderYears() {
        binding.fastGrid.removeAllViews();
        binding.fastGrid.setColumnCount(3);

        int current = Calendar.getInstance().get(Calendar.YEAR);
        int firstYear = current - 5;
        for (int i = 0; i <= 5; i++) {
            final int year = firstYear + i;
            Calendar probe = Calendar.getInstance();
            probe.set(year, Calendar.DECEMBER, 31, 23, 59, 59);
            boolean blocked = step == STEP_TO && probe.getTimeInMillis() < fromDay;
            boolean active = shown.get(Calendar.YEAR) == year;

            binding.fastGrid.addView(fastCell(String.valueOf(year), active, blocked, () -> {
                shown.set(Calendar.DAY_OF_MONTH, 1);
                shown.set(Calendar.YEAR, year);
                grain = GRAIN_DAY;
                render();
            }));
        }
    }

    private View fastCell(String label, boolean active, boolean blocked, Runnable onClick) {
        TextView tv = (TextView) LayoutInflater.from(requireContext())
                .inflate(R.layout.item_fast_cell, binding.fastGrid, false);

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        tv.setLayoutParams(lp);

        tv.setText(label);
        tv.setBackgroundResource(active ? R.drawable.bg_fast_cell_active : R.drawable.bg_fast_cell);
        tv.setTextColor(active
                ? MaterialColors.getColor(tv, com.google.android.material.R.attr.colorOnPrimaryContainer)
                : blocked ? ColorUtils.setAlphaComponent(colorOnSurface, 50) : colorOnSurfaceVariant);
        tv.setAlpha(blocked ? .4f : 1f);
        if (!blocked) tv.setOnClickListener(v -> onClick.run());
        return tv;
    }

    private void applyGridParams(View cell) {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = dp(42);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
        lp.setMargins(0, dp(2), 0, dp(2));
        cell.setLayoutParams(lp);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────

    private void deliver(@Nullable Long from, @Nullable Long to) {
        if (listener != null) listener.onRangeSelected(from, to);
        dismiss();
    }

    private int daysInRange() {
        return (int) Math.round((toDay - fromDay) / 86_400_000d) + 1;
    }

    private String label(long day) {
        return new SimpleDateFormat("MMM d, yyyy", Locale.US).format(new Date(day));
    }

    private static long endOfMonth(Calendar c) {
        Calendar end = (Calendar) c.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        return startOfDay(end.getTimeInMillis());
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
