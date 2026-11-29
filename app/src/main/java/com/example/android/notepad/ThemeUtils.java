/*
 * Helper for the light/dark theme switch (an added midterm feature).
 * The choice is stored in SharedPreferences so it survives app restarts.
 */
package com.example.android.notepad;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public final class ThemeUtils {

    private static final String PREFS_NAME = "notepad_prefs";
    private static final String KEY_DARK = "dark_theme";

    private ThemeUtils() {
    }

    /** Applies the saved theme. Must be called in onCreate BEFORE super.onCreate(). */
    public static void applyTheme(Activity activity) {
        activity.setTheme(isDark(activity) ? R.style.AppThemeDark : R.style.AppTheme);
    }

    public static boolean isDark(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_DARK, false);
    }

    public static void setDark(Context context, boolean dark) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
    }
}
