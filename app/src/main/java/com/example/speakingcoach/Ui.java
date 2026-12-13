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
import android.content.res.ColorStateList;
import com.google.android.material.button.MaterialButton;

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
        if (!dark(c)) return color;
        if (color == WHITE) return WHITE;
        if (color == INK) return 0xFFF0F3F8;
        if (color == MUTED) return 0xFFB1BDCF;
        if (color == BLUE) return accentColor(c);
        if (color == NAVY) return 0xFFE5EBF5;
        if (color == BG) return 0xFFF0F3F8;
        // Many older screens use literal dark semantic colours. Lift those colours
        // in dark mode so text remains readable without changing every screen.
        double luminance = 0.2126 * Color.red(color) / 255.0
                + 0.7152 * Color.green(color) / 255.0
                + 0.0722 * Color.blue(color) / 255.0;
        if (luminance < 0.34) return blend(color, Color.WHITE, 0.66f);
        return color;
    }

    static int resolveSurface(Context c, int color) {
        if (!dark(c)) return color;
        if (color == WHITE) return 0xFF242E3D;
        if (color == BG) return 0xFF171E2A;
        if (color == PALE) return 0xFF303D52;
        // Convert legacy pastel cards into subtle dark semantic surfaces.
        double luminance = 0.2126 * Color.red(color) / 255.0
                + 0.7152 * Color.green(color) / 255.0
                + 0.0722 * Color.blue(color) / 255.0;
        if (luminance > 0.72) {
            float[] hsv = new float[3];
            Color.colorToHSV(color, hsv);
            float hue = hsv[0];
            if (hue >= 85 && hue <= 170) return 0xFF233B36;
            if (hue >= 18 && hue < 55) return 0xFF403426;
            if (hue >= 250 && hue <= 320) return 0xFF342D48;
            if (hue < 18 || hue > 330) return 0xFF402D38;
            if (hue >= 185 && hue < 250) return 0xFF263A55;
            return 0xFF293445;
        }
        return color;
    }

    private static int blend(int from, int to, float amount) {
        float inverse = 1f - amount;
        return Color.rgb(
                Math.round(Color.red(from) * inverse + Color.red(to) * amount),
                Math.round(Color.green(from) * inverse + Color.green(to) * amount),
                Math.round(Color.blue(from) * inverse + Color.blue(to) * amount));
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
        return createPage(a, -1);
    }

    /** Root tab page: content scrolls independently while the four destinations remain fixed. */
    static LinearLayout tabPage(Activity a, int selectedTab) {
        return createPage(a, selectedTab);
    }

    private static LinearLayout createPage(Activity a, int selectedTab) {
        ScrollView scroll = new ScrollView(a);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(dark(a) ? 0xFF171E2A : BG);
        LinearLayout page = column(a);
        page.setPadding(dp(a, 18), dp(a, 20), dp(a, 18), dp(a, 24));
        scroll.addView(page);
        LinearLayout shell = column(a);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        if (selectedTab >= 0) {
            add(shell, tabBar(a, selectedTab));
        } else if (!(a instanceof MainActivity)) {
            LinearLayout nav = row(a);
            nav.setPadding(dp(a,10),dp(a,5),dp(a,10),dp(a,5));
            nav.setBackgroundColor(resolveSurface(a, WHITE));
            Button back = button(a, "← بازگشت", false);
            Button home = button(a, "⌂ خانه", true);
            back.setTextSize(12);
            home.setTextSize(12);
            back.setOnClickListener(v -> a.finish());
            home.setOnClickListener(v -> openTab(a, 0));
            addWeighted(nav, back, 1); horizontalGap(nav,8); addWeighted(nav,home,1);
            add(shell,nav);
        }
        a.setContentView(shell);
        return page;
    }

    private static LinearLayout tabBar(Activity a, int selected) {
        LinearLayout bar = row(a);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(dp(a,7), dp(a,7), dp(a,7), dp(a,7));
        bar.setBackgroundColor(resolveSurface(a, WHITE));
        String[] labels = {"خانه", "مسیر", "تمرین", "کتابخانه"};
        String[] icons = {"⌂", "◎", "✦", "▤"};
        for (int i = 0; i < 4; i++) {
            final int tab = i;
            LinearLayout item = column(a);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(a,4), dp(a,5), dp(a,4), dp(a,5));
            boolean active = i == selected;
            item.setBackground(bg(a, active ? PALE : WHITE, 13));
            TextView icon = text(a, icons[i], 20, active ? BLUE : MUTED, true);
            icon.setGravity(Gravity.CENTER);
            TextView label = text(a, labels[i], 10, active ? BLUE : MUTED, active);
            label.setGravity(Gravity.CENTER);
            add(item, icon); add(item, label);
            item.setClickable(true);
            item.setOnClickListener(v -> openTab(a, tab));
            bar.addView(item, new LinearLayout.LayoutParams(0, dp(a,54), 1f));
        }
        return bar;
    }

    private static void openTab(Activity from, int tab) {
        Class<?> target = tab == 1 ? JourneyActivity.class
                : tab == 2 ? PracticeHubActivity.class
                : tab == 3 ? LibraryActivity.class : MainActivity.class;
        if (from.getClass() == target) return;
        android.content.Intent intent = new android.content.Intent(from, target);
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
        from.startActivity(intent);
        from.finish();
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
        MaterialButton b = new MaterialButton(c);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(14 * ProgressStore.fontScale(c));
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(primary ? (dark(c) ? 0xFF10213A : WHITE) : resolveTextColor(c, NAVY));
        b.setBackgroundTintList(ColorStateList.valueOf(primary ? accentColor(c) : resolveSurface(c, PALE)));
        b.setCornerRadius(dp(c, 14));
        b.setInsetTop(0); b.setInsetBottom(0);
        b.setStrokeWidth(primary ? 0 : dp(c, 1));
        b.setStrokeColor(ColorStateList.valueOf(dark(c) ? 0xFF42516A : BORDER));
        b.setRippleColor(ColorStateList.valueOf(primary ? 0x33FFFFFF : 0x223970E0));
        b.setPadding(dp(c, 13), dp(c, 8), dp(c, 13), dp(c, 8));
        b.setMinimumHeight(dp(c, 46));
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
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color == BLUE ? accentColor(c) : resolveTextColor(c, color)));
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
    static void addBottomBack(Activity activity, LinearLayout page, String label) {
        gap(page, 8);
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
