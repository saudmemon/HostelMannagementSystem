package com.example.hostelmannagementsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * ThemeManager Class
 * 
 * This class manages app theme (Light/Dark) using SharedPreferences.
 * It allows runtime theme switching and persists the user's theme preference.
 * 
 * @author Student Project
 * @version 1.0
 */
public class ThemeManager {

    // SharedPreferences file name for theme
    private static final String PREF_NAME = "HostelAppTheme";

    // Key for storing theme preference
    private static final String KEY_THEME_MODE = "themeMode";

    // Theme mode constants
    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_SYSTEM = 2; // Follow system setting

    // SharedPreferences instance
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    /**
     * Constructor - initializes SharedPreferences
     * 
     * @param context Application context
     */
    public ThemeManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Save theme preference
     * 
     * @param themeMode Theme mode (THEME_LIGHT, THEME_DARK, or THEME_SYSTEM)
     */
    public void saveTheme(int themeMode) {
        editor.putInt(KEY_THEME_MODE, themeMode);
        editor.apply();
    }

    /**
     * Get saved theme preference
     * 
     * @return Saved theme mode (default: THEME_SYSTEM)
     */
    public int getTheme() {
        return prefs.getInt(KEY_THEME_MODE, THEME_SYSTEM);
    }

    public void applyTheme() {
        int themeMode = getTheme();
        int targetMode;
        switch (themeMode) {
            case THEME_LIGHT:
                targetMode = AppCompatDelegate.MODE_NIGHT_NO;
                break;
            case THEME_DARK:
                targetMode = AppCompatDelegate.MODE_NIGHT_YES;
                break;
            case THEME_SYSTEM:
            default:
                targetMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                break;
        }

        // Only apply if the mode is actually different to avoid redundant recreations
        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode);
        }
    }

    public void applyTheme(int themeMode) {
        saveTheme(themeMode);
        applyTheme();
    }

    /**
     * Toggle between light and dark theme
     * If current theme is SYSTEM, switches to the opposite of current actual mode
     */
    public void toggleTheme() {
        int currentTheme = getTheme();
        int newTheme;

        switch (currentTheme) {
            case THEME_LIGHT:
                newTheme = THEME_DARK;
                break;
            case THEME_DARK:
                newTheme = THEME_LIGHT;
                break;
            case THEME_SYSTEM:
            default:
                // If following system, check current mode and switch to opposite
                int currentNightMode = AppCompatDelegate.getDefaultNightMode();
                if (currentNightMode == AppCompatDelegate.MODE_NIGHT_YES) {
                    newTheme = THEME_LIGHT;
                } else {
                    newTheme = THEME_DARK;
                }
                break;
        }

        saveTheme(newTheme);
        applyTheme(newTheme);
    }

    /**
     * Set light theme
     */
    public void setLightTheme() {
        saveTheme(THEME_LIGHT);
        applyTheme(THEME_LIGHT);
    }

    /**
     * Set dark theme
     */
    public void setDarkTheme() {
        saveTheme(THEME_DARK);
        applyTheme(THEME_DARK);
    }

    /**
     * Set system theme (follow device setting)
     */
    public void setSystemTheme() {
        saveTheme(THEME_SYSTEM);
        applyTheme(THEME_SYSTEM);
    }

    /**
     * Check if current theme is dark
     * 
     * @return true if dark theme is active
     */
    public boolean isDarkTheme() {
        return getTheme() == THEME_DARK;
    }

    /**
     * Check if current theme is light
     * 
     * @return true if light theme is active
     */
    public boolean isLightTheme() {
        return getTheme() == THEME_LIGHT;
    }

    /**
     * Get theme name for display
     * 
     * @return Theme name string
     */
    public String getThemeName() {
        int themeMode = getTheme();
        switch (themeMode) {
            case THEME_LIGHT:
                return "Light";
            case THEME_DARK:
                return "Dark";
            case THEME_SYSTEM:
            default:
                return "System Default";
        }
    }
}
