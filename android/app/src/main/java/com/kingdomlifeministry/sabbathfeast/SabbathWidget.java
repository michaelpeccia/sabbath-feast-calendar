package com.kingdomlifeministry.sabbathfeast;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.style.TypefaceSpan;
import android.util.Log;
import android.util.SizeF;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Home-screen widget: the current or next Sabbath and the next appointed time.
// The widget list offers three starting sizes (SabbathWidgetSmall, this standard one,
// SabbathWidgetLarge). Every one of them shows as many lines as its real size and
// text size have room for. How it looks comes from WidgetLook, set in WidgetLookActivity.
// The app sends the upcoming times and a color theme; Android redraws about every 30 minutes.
public class SabbathWidget extends AppWidgetProvider {

    static final String PREFS = "sabbath_widget";
    static final String KEY = "data";
    private static final String TAG = "SabbathWidget";
    private static final Class<?>[] ALL = { SabbathWidgetSmall.class, SabbathWidget.class, SabbathWidgetLarge.class };
    private static final float SPACING = 1.1f;

    // What the widget says right now.
    static class Words {
        String label = "Sabbath & Feast Days";
        String when = "Open the app to set your location";
        String countdown = "";
        String range = "";
        String feast = "";
        String feastLong = "";
        String theme = "midnight";
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        // A widget that can't redraw must never close the app.
        try {
            super.onReceive(context, intent);
        } catch (Exception e) {
            Log.w(TAG, "widget update", e);
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        Words words = words(context);
        for (int id : widgetIds) draw(context, manager, id, words);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        draw(context, manager, id, words(context));
    }

    @Override
    public void onDeleted(Context context, int[] ids) {
        for (int id : ids) WidgetLook.forget(context, id);
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager == null) return;
        Words words = words(context);
        for (Class<?> provider : ALL) {
            for (int id : manager.getAppWidgetIds(new ComponentName(context, provider))) {
                draw(context, manager, id, words);
            }
        }
    }

    // Every widget takes the shared look.
    static void lookForAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (Class<?> provider : ALL) {
            for (int id : manager.getAppWidgetIds(new ComponentName(context, provider))) WidgetLook.forget(context, id);
        }
        updateAll(context);
    }

    // ---------- what it says ----------
    static Words words(Context context) {
        Words w = new Words();
        try {
            String json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null);
            if (json == null) return w;
            JSONObject data = new JSONObject(json);
            w.theme = data.optString("theme", "midnight");
            String startWord = data.optString("startWord", "sunset");
            String endWord = data.optString("endWord", "sunset");
            String startCap = startWord.substring(0, 1).toUpperCase() + startWord.substring(1);
            long now = System.currentTimeMillis();
            w.when = "Open the app to refresh the dates";

            JSONArray sabbaths = data.getJSONArray("sabbaths");
            for (int i = 0; i < sabbaths.length(); i++) {
                JSONObject s = sabbaths.getJSONObject(i);
                long start = s.getLong("start");
                long end = s.getLong("end");
                if (end <= now) continue;
                if (start <= now) {
                    w.label = "Shabbat Shalom";
                    w.when = "Ends at " + endWord + " " + dayTime(end);
                    w.countdown = untilText(end - now);
                    w.range = "Began at " + startWord + " " + dayTime(start);
                } else {
                    w.label = "Sabbath begins";
                    w.when = startCap + " " + dayTime(start);
                    w.countdown = untilText(start - now);
                    w.range = "Ends at " + endWord + " " + dayTime(end);
                }
                break;
            }

            JSONArray feasts = data.getJSONArray("feasts");
            for (int i = 0; i < feasts.length(); i++) {
                JSONObject f = feasts.getJSONObject(i);
                if (f.getLong("end") <= now) continue;
                long start = f.getLong("start");
                String name = f.getString("name");
                w.feast = name + (start <= now ? " · now" : " · " + monthDay(start));
                w.feastLong = start <= now
                    ? "Now: " + name + " · ends " + dayDate(f.getLong("end"))
                    : "Next: " + name + " · " + dayDate(start);
                break;
            }
        } catch (Exception e) {
            w.when = "Open the app to refresh the dates";
        }
        return w;
    }

    // ---------- drawing ----------
    // {upright width, upright height, sideways width, sideways height} in dp, as the home screen reports it.
    static int[] size(Context context, AppWidgetManager manager, int id) {
        float dens = context.getResources().getDisplayMetrics().density;
        Bundle o = manager.getAppWidgetOptions(id);
        int minW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int maxW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH);
        int minH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT);
        int maxH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        AppWidgetProviderInfo info = manager.getAppWidgetInfo(id);
        if (minW <= 0) minW = info == null ? 180 : Math.round(info.minWidth / dens);
        if (minH <= 0) minH = info == null ? 110 : Math.round(info.minHeight / dens);
        return new int[] { minW, Math.max(maxH, minH), Math.max(maxW, minW), minH };
    }

    static void draw(Context context, AppWidgetManager manager, int id, Words words) {
        WidgetLook look = WidgetLook.load(context, id).theme(words.theme);
        int[] z = size(context, manager, id);
        RemoteViews views;
        if (Build.VERSION.SDK_INT >= 31) {
            // Some home screens (Motorola's for one) give a taller or narrower space than
            // they report. Android picks the largest of these that fits the true size.
            // It allows 16 at most.
            Map<SizeF, RemoteViews> all = new HashMap<>();
            for (int w : new int[] { z[0] * 84 / 100, z[0] * 92 / 100, z[0] }) {
                for (int h : new int[] { z[1] - 12, z[1] + 4, z[1] + 20, z[1] + 34 }) {
                    all.put(new SizeF(w, h), build(context, words, w, h, look));
                }
            }
            for (int h : new int[] { z[3], z[3] + 12, z[3] + 24 }) {
                all.put(new SizeF(z[2], h), build(context, words, z[2], h, look));
            }
            views = new RemoteViews(all);
        } else {
            views = new RemoteViews(build(context, words, z[2], z[3], look), build(context, words, z[0], z[1], look));
        }
        manager.updateAppWidget(id, views);
    }

    static RemoteViews build(Context context, Words words, int w, int h, WidgetLook look) {
        RemoteViews v = new RemoteViews(context.getPackageName(),
            look.shadow() ? R.layout.sabbath_widget_shadow : R.layout.sabbath_widget);
        v.setInt(R.id.kl_fill, "setColorFilter", look.fill());
        v.setInt(R.id.kl_fill, "setImageAlpha", look.alpha());
        v.setInt(R.id.kl_shade, "setImageAlpha", look.shade() ? look.alpha() : 0);
        v.setInt(R.id.kl_edge, "setImageAlpha", look.alpha());
        v.setInt(R.id.kl_bar, "setBackgroundColor", look.accent());
        v.setTextColor(R.id.widget_label, look.accent());
        v.setTextColor(R.id.widget_countdown, look.main());
        v.setTextColor(R.id.widget_when, look.soft());
        v.setTextColor(R.id.widget_range, look.soft());
        v.setTextColor(R.id.widget_feast, look.feast());

        // The most useful lines get their room first; the rest show if they fit.
        float bw = w - 45, left = h - 20;
        int big = h >= 200 ? 32 : h >= 90 ? 26 : 22;
        String count = words.countdown.isEmpty() && h < 90 ? "Open the app" : words.countdown;
        left -= line(context, v, R.id.widget_label, words.label, true, bw, left * 0.42f, 14, 1, 0, look);
        left -= line(context, v, R.id.widget_countdown, count, true, bw, left, big, 1, 0, look);
        left -= line(context, v, R.id.widget_when, words.when, false, bw, left, 14, 2, 1, look);
        left -= line(context, v, R.id.widget_feast, w >= 250 ? words.feastLong : words.feast, false, bw, left, 14, 2, 4, look);
        line(context, v, R.id.widget_range, words.range, false, bw, left, 14, 1, 1, look);

        Intent open = new Intent(context, MainActivity.class);
        v.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(
            context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }

    // One piece of text, up to `rows` lines, shrunk a little if that makes it fit the
    // width. Hidden when there is no room left. Returns the height it used, in dp.
    private static float line(Context context, RemoteViews v, int id, String s, boolean bold, float wDp,
                              float leftDp, float base, int rows, float gap, WidgetLook look) {
        float dens = context.getResources().getDisplayMetrics().density;
        float scale = Math.max(1f, Math.min(context.getResources().getConfiguration().fontScale, 1.5f));
        float max = Math.max(8f, base * scale * look.size / 100f);
        // The heading and countdown shrink as far as they must, so they are never cut off.
        // The other lines need a full row at their smallest, or they stay hidden.
        float min = bold ? 8f : Math.max(8f, max * 0.72f);
        if (s.isEmpty() || (!bold && leftDp - gap < min * 1.32f)) {
            v.setViewVisibility(id, View.GONE);
            return 0;
        }
        // Home screens can report a width slightly larger than they give, so leave slack.
        int w = Math.max(40, Math.round((wDp - 6) * dens));
        float room = Math.max(1, (leftDp - gap) * dens);
        TextPaint p = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create(look.family(), bold ? Typeface.BOLD : Typeface.NORMAL));
        // One row, shrunk a little, reads better than two. Wrap only when that fails.
        p.setTextSize(min * dens);
        if (p.measureText(s) <= w) {
            rows = 1;
        } else if (rows < 2 || leftDp - gap < min * 1.32f * 2) {
            rows = 1;
            min = 8f;
        }
        float size = max;
        StaticLayout l;
        int fits;
        while (true) {
            p.setTextSize(size * dens);
            l = StaticLayout.Builder.obtain(s, 0, s.length(), p, w)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0, SPACING).setIncludePad(false)
                .setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE).build();
            fits = 1;
            while (fits < Math.min(rows, l.getLineCount()) && l.getLineBottom(fits) <= room) fits++;
            if ((l.getLineCount() <= fits && l.getHeight() <= room) || size - 0.5f < min) break;
            size -= 0.5f;
        }
        // Half a time or a date is worse than none.
        if (!bold && l.getLineCount() > fits) {
            v.setViewVisibility(id, View.GONE);
            return 0;
        }
        SpannableString t = new SpannableString(s);
        t.setSpan(new TypefaceSpan(look.family()), 0, s.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        v.setTextViewText(id, t);
        v.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_PX, size * dens);
        v.setInt(id, "setMaxLines", fits);
        v.setViewVisibility(id, View.VISIBLE);
        return l.getLineBottom(fits - 1) / dens + gap;
    }

    static String dayTime(long t) {
        return new SimpleDateFormat("EEE h:mm a", Locale.getDefault()).format(new Date(t));
    }

    static String dayDate(long t) {
        return new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(new Date(t));
    }

    static String monthDay(long t) {
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(t));
    }

    static String untilText(long ms) {
        long minutes = ms / 60000;
        if (minutes < 60) return "in " + minutes + " min";
        long hours = minutes / 60;
        if (hours < 36) return "in " + hours + (hours == 1 ? " hour" : " hours");
        long days = Math.round(hours / 24.0);
        return "in " + days + (days == 1 ? " day" : " days");
    }
}
