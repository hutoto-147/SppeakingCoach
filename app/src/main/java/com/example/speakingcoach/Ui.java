package com.example.speakingcoach;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

final class Ui {
    static final int NAVY = Color.rgb(25, 43, 76);
    static final int BLUE = Color.rgb(57, 112, 224);
    static final int INK = Color.rgb(35, 48, 68);
    static final int MUTED = Color.rgb(111, 124, 145);
    static final int BG = Color.rgb(246, 248, 252);
    static final int WHITE = Color.WHITE;
    static final int PALE = Color.rgb(231, 239, 253);
    static final int GREEN = Color.rgb(34, 151, 111);
    static final int PURPLE = Color.rgb(126, 91, 191);
    static final int ORANGE = Color.rgb(222, 143, 54);
    static final int BORDER = Color.rgb(229, 234, 242);

    private Ui() { }

    static int dp(Context c, int value) {
        return (int) (value * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static boolean dark(Context c) {
        String mode = ProgressStore.theme(c);
        if ("dark".equals(mode)) return true;
        if ("system".equals(mode)) {
            int night = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return night == Configuration.UI_MODE_NIGHT_YES;
        }
        return false;
    }

    static int accentColor(Context c) {
        String accent = ProgressStore.accent(c);
        if ("green".equals(accent)) return dark(c) ? 0xFF62D6A6 : 0xFF168A63;
        if ("purple".equals(accent)) return dark(c) ? 0xFFB9A0F5 : 0xFF7650BD;
        if ("rose".equals(accent)) return dark(c) ? 0xFFFF9DB5 : 0xFFC64E72;
        return dark(c) ? 0xFF8FB5FF : 0xFF3970E0;
    }

    static int resolveTextColor(Context c, int color) {
        if (color == INK) return dark(c) ? 0xFFF0F3F8 : INK;
        if (color == MUTED) return dark(c) ? 0xFFB1BDCF : MUTED;
        if (color == BLUE) return accentColor(c);
        if (color == NAVY) return dark(c) ? 0xFFE5EBF5 : NAVY;
        if (color == BG) return dark(c) ? 0xFF171E2A : BG;
        return color;
    }

    static int resolveSurface(Context c, int color) {
        if (color == WHITE) return dark(c) ? 0xFF242E3D : WHITE;
        if (color == BG) return dark(c) ? 0xFF171E2A : BG;
        if (color == PALE && dark(c)) return 0xFF303D52;
        return color;
    }

    static GradientDrawable bg(Context c, int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(resolveSurface(c, color));
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    static GradientDrawable gradient(Context c, int start, int end, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{start, end});
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    static TextView text(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp * ProgressStore.fontScale(c));
        t.setTextColor(resolveTextColor(c, color));
        t.setLineSpacing(dp(c, 3), 1.08f);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    static TextView title(Context c, String s, int sp) { return text(c, s, sp, INK, true); }

    static TextView english(Context c, String value, int sp, int color, boolean bold) {
        TextView t = text(c, value, sp, color, bold);
        t.setTextDirection(View.TEXT_DIRECTION_LTR);
        t.setGravity(Gravity.START);
        return t;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout page(Activity a) {
        ScrollView scroll = new ScrollView(a);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(dark(a) ? 0xFF171E2A : BG);
        LinearLayout page = column(a);
        page.setPadding(dp(a, 18), dp(a, 22), dp(a, 18), dp(a, 30));
        scroll.addView(page);
        a.setContentView(scroll);
        return page;
    }

    static LinearLayout card(Context c, int background) {
        LinearLayout card = column(c);
        card.setPadding(dp(c, 17), dp(c, 16), dp(c, 17), dp(c, 16));
        card.setBackground(bg(c, background, 18));
        card.setElevation(dp(c, 1));
        return card;
    }

    static LinearLayout outlinedCard(Context c) {
        LinearLayout card = card(c, WHITE);
        GradientDrawable d = bg(c, WHITE, 18);
        d.setStroke(dp(c, 1), dark(c) ? 0xFF3A4658 : BORDER);
        card.setBackground(d);
        return card;
    }

    static Button button(Context c, String title, boolean primary) {
        Button b = new Button(c);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(14 * ProgressStore.fontScale(c));
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(primary ? WHITE : resolveTextColor(c, NAVY));
        b.setBackground(bg(c, primary ? accentColor(c) : PALE, 14));
        b.setPadding(dp(c, 13), dp(c, 8), dp(c, 13), dp(c, 8));
        b.setMinimumHeight(dp(c, 48));
        b.setGravity(Gravity.CENTER);
        return b;
    }

    static TextView chip(Context c, String value, int background, int foreground) {
        TextView t = text(c, value, 11, foreground, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 11), dp(c, 6), dp(c, 11), dp(c, 6));
        t.setBackground(bg(c, background, 30));
        return t;
    }

    static ProgressBar progress(Context c, int max, int value, int color) {
        ProgressBar bar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(1, max));
        bar.setProgress(Math.max(0, Math.min(value, max)));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color == BLUE ? accentColor(c) : color));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(dark(c) ? 0xFF3A4658 : 0xFFE9EDF4));
        bar.setMinimumHeight(dp(c, 8));
        return bar;
    }

    static void add(LinearLayout parent, View child) {
        parent.addView(child, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }
    static void addWrap(LinearLayout parent, View child) {
        parent.addView(child, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }
    static void addWeighted(LinearLayout parent, View child, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        parent.addView(child, p);
    }
    static void addWithMargins(LinearLayout parent, View child, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(parent.getContext(), left), dp(parent.getContext(), top), dp(parent.getContext(), right), dp(parent.getContext(), bottom));
        parent.addView(child, p);
    }
    static void gap(LinearLayout parent, int heightDp) {
        View v = new View(parent.getContext());
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(parent.getContext(), heightDp)));
    }
    static void horizontalGap(LinearLayout parent, int widthDp) {
        View v = new View(parent.getContext());
        parent.addView(v, new LinearLayout.LayoutParams(dp(parent.getContext(), widthDp), 1));
    }
    static void section(LinearLayout page, String heading, String subtitle) {
        add(page, title(page.getContext(), heading, 19));
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            gap(page, 3);
            add(page, text(page.getContext(), subtitle, 12, MUTED, false));
        }
        gap(page, 11);
    }
}
