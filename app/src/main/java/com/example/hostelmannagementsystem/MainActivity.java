package com.example.hostelmannagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hostelmannagementsystem.activities.AdminDashboardActivity;
import com.example.hostelmannagementsystem.activities.LoginActivity;
import com.example.hostelmannagementsystem.activities.StudentDashboardActivity;
import com.example.hostelmannagementsystem.utils.SessionManager;
import com.example.hostelmannagementsystem.utils.ThemeManager;

/**
 * MainActivity (Splash Screen)
 * 
 * This is the launcher activity that serves as a splash screen.
 * It checks the user's login state and redirects accordingly:
 * - If logged in → appropriate dashboard (Student/Admin)
 * - If not logged in → Login screen
 * 
 * Also applies the saved theme preference on app start.
 * 
 * @author Student Project
 * @version 1.0
 */
public class MainActivity extends AppCompatActivity {

    // Splash screen display duration (in milliseconds)
    private static final int SPLASH_DURATION = 2000;

    // Session manager for checking login state
    private SessionManager sessionManager;

    // Theme manager for applying saved theme
    private ThemeManager themeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // No need to apply theme here as AppController handles it globally

        setContentView(R.layout.activity_main);

        // Initialize session manager
        sessionManager = new SessionManager(this);

        // Use handler to delay the redirect (splash screen effect)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing()) {
                checkLoginAndRedirect();
            }
        }, SPLASH_DURATION);
    }

    /**
     * Check login state and redirect to appropriate screen
     */
    private void checkLoginAndRedirect() {
        Intent intent;

        if (sessionManager.isLoggedIn()) {
            // User is logged in, check their role
            if (sessionManager.isAdmin()) {
                // Redirect to Admin Dashboard
                intent = new Intent(this, AdminDashboardActivity.class);
            } else {
                // Redirect to Student Dashboard
                intent = new Intent(this, StudentDashboardActivity.class);
            }
        } else {
            // User is not logged in, redirect to Login screen
            intent = new Intent(this, LoginActivity.class);
        }

        // Start the appropriate activity
        startActivity(intent);

        // Finish splash activity so user can't go back to it
        finish();
    }

    /**
     * Override onBackPressed to prevent going back during splash
     */
    @Override
    public void onBackPressed() {
        // Do nothing - prevent back button during splash
    }
}