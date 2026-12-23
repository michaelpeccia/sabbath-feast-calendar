package com.kingdomlifeministry.sabbathfeast;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Text size, background, transparency, text color and font, with a live
 * preview over the phone's own wallpaper. Opened from a widget (press and hold,
 * then the pencil) it changes that one; opened from the app it changes them all.
 */
public class WidgetLookActivity extends Activity {

    private static final int GOLD = 0xFFE6C27A, INK = 0xFFF4EDE0, PANEL = 0xFF14141F;

    private int id;               // 0 means every widget
    private int w = 300, h = 150;
    private WidgetLook look;
    private SabbathWidget.Words words;
    private FrameLayout stage;
    private LinearLayout colors, fonts, inks, accents;
    private float dens;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        dens = getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        // Backing out of a first placement on Android 11 and older cancels it.
        setResult(RESULT_CANCELED, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
        AppWidgetManager m = AppWidgetManager.getInstance(this);
        if (id != 0) {
            AppWidgetProviderInfo info = m.getAppWidgetInfo(id);
            if (info == null || !getPackageName().equals(info.provider.getPackageName())) { finish(); return; }
            int[] z = SabbathWidget.size(this, m, id);
            w = z[0];
            h = z[1];
        }
        words = SabbathWidget.words(this);
        look = WidgetLook.load(this, id).theme(words.theme);
        setContentView(page());
        draw();
    }

    private int px(float dp) { return Math.round(dp * dens); }

    private View page() {
        LinearLayout root = column();
        root.setOnApplyWindowInsetsListener((v, in) -> {
            v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                    in.getSystemWindowInsetRight(), 0);
            return in;
        });
        stage = new FrameLayout(this);
        root.addView(stage, new LinearLayout.LayoutParams(-1, 0, 2));

        LinearLayout p = column();
        p.setPadding(px(20), px(6), px(20), px(20));
        p.addView(slider("Text size", WidgetLook.MIN_SIZE, WidgetLook.MAX_SIZE, look.size, n -> look.size = n));
        p.addView(slider("Transparency", 0, 100, look.clear, n -> look.clear = n));
        p.addView(heading("Background"));
        p.addView(scroller(colors = row()));
        p.addView(heading("Font"));
        p.addView(scroller(fonts = row()));
        p.addView(heading("Text color"));
        p.addView(scroller(inks = row()));
        p.addView(heading("Accent color (heading and feast)"));
        p.addView(scroller(accents = row()));
        ScrollView s = new ScrollView(this);
        s.addView(p);

        LinearLayout foot = row();
        foot.setPadding(px(16), px(8), px(16), px(12));
        if (id != 0) {
            foot.addView(button("Use on all widgets", false, () -> save(true)), new LinearLayout.LayoutParams(0, px(48), 1));
            View gap = new View(this);
            foot.addView(gap, new LinearLayout.LayoutParams(px(10), 1));
        }
        foot.addView(button("Save", true, () -> save(id == 0)), new LinearLayout.LayoutParams(0, px(48), 1));

        LinearLayout panel = column();
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PANEL);
        bg.setCornerRadii(new float[] {px(24), px(24), px(24), px(24), 0, 0, 0, 0});
        panel.setBackground(bg);
        panel.addView(s, new LinearLayout.LayoutParams(-1, 0, 1));
        panel.addView(foot);
        panel.setOnApplyWindowInsetsListener((v, in) -> {
            v.setPadding(0, px(10), 0, in.getSystemWindowInsetBottom());
            return in;
        });
        root.addView(panel, new LinearLayout.LayoutParams(-1, 0, 3));
        return root;
    }

    private void save(boolean all) {
        AppWidgetManager m = AppWidgetManager.getInstance(this);
        if (all) {
            look.save(this, 0);
            SabbathWidget.lookForAll(this);
        } else {
            look.save(this, id);
            SabbathWidget.draw(this, m, id, words);
        }
        setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
        finish();
    }

    /* ── redraw everything that shows the current choice ──────────────── */

    private void draw() {
        dots(colors, WidgetLook.BG_NAMES, WidgetLook.BG, look.bg, n -> look.bg = n);
        chips(fonts, WidgetLook.FONT_NAMES, WidgetLook.FONT, look.font, n -> look.font = n);
        dots(inks, WidgetLook.INK_NAMES, WidgetLook.INK, look.ink, n -> look.ink = n);
        dots(accents, WidgetLook.INK_NAMES, WidgetLook.INK, look.accent, n -> look.accent = n);
        preview();
    }

    private void preview() {
        if (stage.getWidth() == 0) { stage.post(this::preview); return; }
        stage.removeAllViews();
        try {
            View v = SabbathWidget.build(this, words, w, h, look).apply(this, stage);
            float fit = Math.min(1f, Math.min((stage.getWidth() - px(24)) / (float) px(w),
                                              (stage.getHeight() - px(24)) / (float) px(h)));
            v.setScaleX(fit);
            v.setScaleY(fit);
            stage.setClipChildren(false);
            stage.addView(v, new FrameLayout.LayoutParams(px(w), px(h), Gravity.CENTER));
        } catch (RuntimeException e) { Log.w("SabbathWidget", "preview", e); }
        View cover = new View(this);     // the preview is only for looking at
        cover.setClickable(true);
        cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        stage.addView(cover, new FrameLayout.LayoutParams(-1, -1));
    }

    /* ── pieces ───────────────────────────────────────────────────────── */

    private interface Pick { void set(int n); }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private View scroller(LinearLayout l) {
        HorizontalScrollView s = new HorizontalScrollView(this);
        s.setHorizontalScrollBarEnabled(false);
        s.addView(l);
        return s;
    }

    private TextView label(String s, float sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    private View heading(String s) {
        TextView t = label(s, 14, GOLD);
        t.setPadding(0, px(16), 0, px(8));
        return t;
    }

    private View slider(String name, int min, int max, int at, Pick pick) {
        LinearLayout l = column();
        LinearLayout top = row();
        top.setPadding(0, px(14), 0, px(2));
        top.addView(label(name, 14, GOLD), new LinearLayout.LayoutParams(0, -2, 1));
        TextView n = label(at + "%", 14, INK);
        top.addView(n);
        l.addView(top);
        SeekBar b = new SeekBar(this);
        b.setMax((max - min) / 5);
        b.setProgress((at - min) / 5);
        b.setContentDescription(name);
        b.setMinimumHeight(px(40));
        b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int v, boolean user) {
                if (!user) return;
                pick.set(min + v * 5);
                n.setText((min + v * 5) + "%");
                preview();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        l.addView(b);
        return l;
    }

    /** Color swatches. A color of 0 is the automatic choice, drawn as an "A". */
    private void dots(LinearLayout to, String[] names, int[] shades, int on, Pick pick) {
        to.removeAllViews();
        for (int i = 0; i < shades.length; i++) {
            final int n = i;
            TextView dot = label(shades[i] == 0 ? "A" : "", 16, INK);
            dot.setGravity(Gravity.CENTER);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(shades[i]);
            g.setStroke(px(on == i ? 3 : 1), on == i ? GOLD : 0x66FFFFFF);
            dot.setBackground(g);
            dot.setContentDescription(names[i]);
            dot.setSelected(on == i);
            dot.setOnClickListener(v -> { pick.set(n); draw(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(px(44), px(44));
            lp.rightMargin = px(10);
            to.addView(dot, lp);
        }
    }

    private void chips(LinearLayout to, String[] names, String[] faces, int on, Pick pick) {
        to.removeAllViews();
        for (int i = 0; i < names.length; i++) {
            final int n = i;
            TextView t = label(names[i], 16, i == on ? PANEL : INK);
            if (faces != null) t.setTypeface(Typeface.create(faces[i], Typeface.NORMAL));
            t.setGravity(Gravity.CENTER);
            t.setPadding(px(16), 0, px(16), 0);
            t.setBackground(pill(i == on));
            t.setSelected(i == on);
            t.setOnClickListener(v -> { pick.set(n); draw(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, px(44));
            lp.rightMargin = px(8);
            to.addView(t, lp);
        }
    }

    private GradientDrawable pill(boolean solid) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(px(24));
        g.setColor(solid ? GOLD : Color.TRANSPARENT);
        g.setStroke(px(1), solid ? GOLD : 0x66FFFFFF);
        return g;
    }

    private View button(String s, boolean solid, Runnable go) {
        TextView t = label(s, 16, solid ? PANEL : INK);
        t.setGravity(Gravity.CENTER);
        t.setBackground(pill(solid));
        t.setOnClickListener(v -> go.run());
        return t;
    }
}
