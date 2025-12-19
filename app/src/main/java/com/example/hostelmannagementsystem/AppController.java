package com.example.hostelmannagementsystem;

import android.app.Application;
import com.example.hostelmannagementsystem.utils.ThemeManager;

/**
 * AppController Class
 * 
 * Global Application class that initializes settings before any activity
 * starts.
 * This is the best place to apply the saved theme to prevent recreation loops.
 * 
 * @author Student Project
 * @version 1.0
 */
public class AppController extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Apply theme globally on app start
        ThemeManager themeManager = new ThemeManager(this);
        themeManager.applyTheme();
    }
}
