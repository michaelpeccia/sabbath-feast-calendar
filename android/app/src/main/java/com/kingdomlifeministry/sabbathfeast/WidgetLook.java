package com.kingdomlifeministry.sabbathfeast;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/** How one widget looks. Id 0 is the look new widgets start with. */
final class WidgetLook {

    static final String[] BG_NAMES = {"Match the app", "Navy", "Black", "Indigo", "Violet", "Royal blue", "Teal",
        "Forest", "Burgundy", "Brown", "Slate", "Silver", "Cream", "White"};
    static final int[] BG = {0, 0xFF1B1A40, 0xFF0B0B0D, 0xFF312A7A, 0xFF4F2470, 0xFF17408B, 0xFF0E4B57,
        0xFF1D4430, 0xFF5A1828, 0xFF43301F, 0xFF3A4350, 0xFFC9CDD6, 0xFFF4EBD6, 0xFFFFFFFF};
    // Fonts every Android phone carries. A home screen can't load an app's own.
    static final String[] FONT_NAMES = {"Clean", "Classic", "Light", "Condensed", "Handwritten",
        "Script", "Typewriter", "Small caps"};
    static final String[] FONT = {"sans-serif", "serif", "sans-serif-light", "sans-serif-condensed",
        "casual", "cursive", "serif-monospace", "sans-serif-smallcaps"};
    // Used for both the words and the accents. The first one follows the background.
    static final String[] INK_NAMES = {"Automatic", "White", "Cream", "Silver", "Gold", "Amber", "Rose",
        "Lavender", "Sky blue", "Aqua", "Mint", "Black", "Navy", "Royal blue", "Violet", "Burgundy",
        "Forest", "Dark gold"};
    static final int[] INK = {0, 0xFFFFFFFF, 0xFFF4EDE0, 0xFFC9CDD6, 0xFFE6C27A, 0xFFFFB74D, 0xFFF5A9B8,
        0xFFCDB8F5, 0xFF9CCBFF, 0xFF7FE0E0, 0xFFA8E6B8, 0xFF000000, 0xFF1B1A40, 0xFF17408B, 0xFF4F2470,
        0xFF7A1C32, 0xFF1D4430, 0xFF7A5A1E};

    static final int MIN_SIZE = 50, MAX_SIZE = 150;

    int size = 100;   // percent
    int clear = 5;    // percent see-through
    int bg = 0, font = 0, ink = 0, accent = 0;

    // The app color themes: background, label, main text, secondary text, feast line.
    private int[] colors = palette("midnight");

    static int[] palette(String theme) {
        switch (theme) {
            case "parchment": return new int[] {0xFFFFFAF0, 0xFF8A5D0B, 0xFF2A2118, 0xFF6B5D4A, 0xFF5546A8};
            case "royal":     return new int[] {0xFF12274A, 0xFFECC76B, 0xFFEEF3FB, 0xFFA7B7D3, 0xFF6AA6FF};
            case "olive":     return new int[] {0xFF222716, 0xFFDCB75C, 0xFFF1EFE3, 0xFFBBB99E, 0xFFA7C46F};
            case "black":     return new int[] {0xFF141414, 0xFFE2BA52, 0xFFF5F1E6, 0xFFAAA59B, 0xFFD9B866};
            default:          return new int[] {0xFF1F1A45, 0xFFE3C27A, 0xFFF2EEE3, 0xFFB9B2D6, 0xFF8B7CF0};
        }
    }

    WidgetLook theme(String name) { colors = palette(name); return this; }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(SabbathWidget.PREFS, Context.MODE_PRIVATE);
    }

    static WidgetLook load(Context c, int id) {
        SharedPreferences p = prefs(c);
        WidgetLook l = new WidgetLook();
        String s = p.getString("look-" + id, p.getString("look-0", null));
        if (s == null) return l;
        try {
            String[] v = s.split(",");
            l.size = clamp(Integer.parseInt(v[0]), MIN_SIZE, MAX_SIZE);
            l.clear = clamp(Integer.parseInt(v[1]), 0, 100);
            l.bg = clamp(Integer.parseInt(v[2]), 0, BG.length - 1);
            l.font = clamp(Integer.parseInt(v[3]), 0, FONT.length - 1);
            l.ink = clamp(Integer.parseInt(v[4]), 0, INK.length - 1);
            l.accent = clamp(Integer.parseInt(v[5]), 0, INK.length - 1);
        } catch (RuntimeException e) { return new WidgetLook(); }
        return l;
    }

    void save(Context c, int id) {
        prefs(c).edit().putString("look-" + id,
                size + "," + clear + "," + bg + "," + font + "," + ink + "," + accent).apply();
    }

    static void forget(Context c, int id) {
        if (id != 0) prefs(c).edit().remove("look-" + id).apply();
    }

    private static int clamp(int v, int a, int b) { return Math.max(a, Math.min(b, v)); }

    String family() { return FONT[font]; }

    int fill() { return bg == 0 ? colors[0] : BG[bg]; }

    boolean lightBg() { return light(fill()); }

    /** Darker toward the bottom, on the picked colors only. */
    boolean shade() { return bg != 0 && !lightBg(); }

    private static boolean light(int k) {
        return Color.red(k) * 299 + Color.green(k) * 587 + Color.blue(k) * 114 > 110000;
    }

    boolean darkInk() { return ink == 0 ? lightBg() : !light(INK[ink]); }

    int main() { return ink != 0 ? INK[ink] : bg == 0 ? colors[2] : lightBg() ? 0xFF1B1A40 : 0xFFF4EDE0; }

    /** Times, a step quieter than the countdown. */
    int soft() {
        if (ink != 0) return (INK[ink] & 0x00FFFFFF) | 0xE0000000;
        return bg == 0 ? colors[3] : lightBg() ? 0xFF3A3850 : 0xFFD5D0DE;
    }

    /** The heading and the bar. */
    int accent() {
        if (accent != 0) return INK[accent];
        return bg == 0 && ink == 0 ? colors[1] : darkInk() ? 0xFF7A5A1E : 0xFFE6C27A;
    }

    /** The feast line keeps its theme color until someone picks their own. */
    int feast() { return bg == 0 && ink == 0 && accent == 0 ? colors[4] : accent(); }

    /** Light words over a photo need a shadow once the background thins out. */
    boolean shadow() { return clear > 25 && !darkInk(); }

    int alpha() { return Math.round(255 * (100 - clear) / 100f); }
}
