package com.liskovsoft.leankeyboard.addons.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import com.liskovsoft.leankeyboard.utils.LeanKeyPreferences;

/**
 * Gboard-style colour palettes. Same layout and styling for every theme, only the (muted, low-luminance) colours change.
 */
public final class GbPalette {
    public final int panel;       // keyboard panel
    public final int strip;       // suggestion strip band
    public final int key;         // key tile
    public final int mod;         // function key tile (shift, delete, ?123, arrows)
    public final int chip;        // suggestion chip
    public final int action;      // action (search/enter) key
    public final int text;        // key/chip text and icons
    public final int focusBg;     // focused key/chip background
    public final int focusFg;     // focused key/chip text and icons
    public final int chipFocusBg; // focused suggestion chip (very light grey, >= 7:1 contrast with focusFg)

    private GbPalette(int panel, int strip, int key, int chip, int action, int text, int focusBg, int focusFg) {
        this(panel, strip, key, key, chip, action, text, focusBg, focusFg, focusBg);
    }

    private GbPalette(int panel, int strip, int key, int chip, int action, int text, int focusBg, int focusFg, int chipFocusBg) {
        this(panel, strip, key, key, chip, action, text, focusBg, focusFg, chipFocusBg);
    }

    private GbPalette(int panel, int strip, int key, int mod, int chip, int action, int text, int focusBg, int focusFg, int chipFocusBg) {
        this.panel = panel;
        this.strip = strip;
        this.key = key;
        this.mod = mod;
        this.chip = chip;
        this.action = action;
        this.text = text;
        this.focusBg = focusBg;
        this.focusFg = focusFg;
        this.chipFocusBg = chipFocusBg;
    }

    // Measured from Gboard on Google TV
    private static final GbPalette GBOARD = new GbPalette(
            0xff191d23, 0xff1c2128, 0xff272d34, 0xff292d35, 0xff3d5170, 0xffe8eaed, 0xffffffff, 0xff202124);
    private static final GbPalette CRIMSON = new GbPalette(
            0xff1c1416, 0xff21171a, 0xff322428, 0xff35262b, 0xff6e2b37, 0xfff1e7e9, 0xfff7eff1, 0xff2a171c);
    private static final GbPalette PLUM = new GbPalette(
            0xff1a1620, 0xff1f1a26, 0xff2d2735, 0xff302a39, 0xff54406f, 0xffece7f2, 0xfff4f0f8, 0xff221b2a);
    private static final GbPalette FOREST = new GbPalette(
            0xff151b18, 0xff19201c, 0xff25302a, 0xff28332d, 0xff3e5c49, 0xffe6ede8, 0xffeff5f1, 0xff17201b);
    // Keychron: dark grey modifiers, lighter grey alphas, dark red accent
    private static final GbPalette KEYCHRON = new GbPalette(
            0xff1c1c1e, 0xff202022, 0xff3a3a3d, 0xff2a2a2c, 0xff2e2e31, 0xff8c2a2f, 0xffe9e9ea, 0xfff2f2f2, 0xff1c1c1e, 0xffe0e0e1);
    // Nord: polar night base, snow storm text, frost focus and accent
    private static final GbPalette NORD = new GbPalette(
            0xff2e3440, 0xff313744, 0xff3b4252, 0xff434c5e, 0xff3b4252, 0xff5e81ac, 0xffeceff4, 0xff88c0d0, 0xff2e3440, 0xff88c0d0);

    public static GbPalette get(Context context) {
        String theme = LeanKeyPreferences.instance(context).getCurrentTheme();

        if ("Crimson".equals(theme)) {
            return CRIMSON;
        } else if ("Plum".equals(theme)) {
            return PLUM;
        } else if ("Forest".equals(theme)) {
            return FOREST;
        } else if ("Keychron".equals(theme)) {
            return KEYCHRON;
        } else if ("Nord".equals(theme)) {
            return NORD;
        }

        return GBOARD;
    }

    private static float dp(Context context, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    private static GradientDrawable topRounded(Context context, int color) {
        float r = dp(context, 14);
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        return d;
    }

    public Drawable panelDrawable(Context context) {
        return topRounded(context, panel);
    }

    public Drawable stripDrawable(Context context) {
        return topRounded(context, strip);
    }

    public Drawable chipDrawable(Context context) {
        float r = dp(context, 18);
        GradientDrawable selected = new GradientDrawable();
        selected.setColor(chipFocusBg);
        selected.setCornerRadius(r);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(chip);
        normal.setCornerRadius(r);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_selected}, selected);
        states.addState(new int[]{}, normal);
        return states;
    }

    public ColorStateList chipTextColors() {
        return new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_selected}, new int[]{}},
                new int[]{focusFg, text});
    }
}
