package com.example.hostelmannagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hostelmannagementsystem.R;
import com.example.hostelmannagementsystem.database.DatabaseHelper;
import com.example.hostelmannagementsystem.models.User;
import com.example.hostelmannagementsystem.utils.SessionManager;
import com.example.hostelmannagementsystem.utils.ThemeManager;

/**
 * LoginActivity
 * 
 * Handles user authentication (login) for the app.
 * Validates credentials against SQLite database and creates session on success.
 * 
 * @author Student Project
 * @version 1.0
 */
public class LoginActivity extends AppCompatActivity {

    // UI Components
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ProgressBar progressBar;

    // Database and Session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private ThemeManager themeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        themeManager = new ThemeManager(this);
        themeManager.applyTheme();

        setContentView(R.layout.activity_login);

        // Initialize helpers
        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        // Check if already logged in
        if (sessionManager.isLoggedIn()) {
            redirectToDashboard();
            return;
        }

        // Initialize UI components
        initializeViews();

        // Set up click listeners
        setupClickListeners();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        // Hide progress bar initially
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    /**
     * Set up click listeners for buttons
     */
    private void setupClickListeners() {
        // Login button click
        btnLogin.setOnClickListener(v -> attemptLogin());

        // Register link click
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Attempt to login with provided credentials
     */
    private void attemptLogin() {
        // Get input values
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(email, password)) {
            return;
        }

        // Show progress
        showProgress(true);

        // Authenticate user
        User user = databaseHelper.loginUser(email, password);

        if (user != null) {
            // Login successful
            // Create session
            sessionManager.createLoginSession(
                    user.getId(),
                    user.getRole(),
                    user.getName(),
                    user.getEmail(),
                    user.getRoomNumber());

            Toast.makeText(this, "Welcome, " + user.getName() + "!",
                    Toast.LENGTH_SHORT).show();

            // Redirect to appropriate dashboard
            redirectToDashboard();
        } else {
            // Login failed
            showProgress(false);
            Toast.makeText(this, "Invalid email or password",
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Validate user inputs
     * 
     * @param email    Email input
     * @param password Password input
     * @return true if inputs are valid
     */
    private boolean validateInputs(String email, String password) {
        // Check email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return false;
        }

        // Check password
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Show or hide progress indicator
     */
    private void showProgress(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        btnLogin.setEnabled(!show);
    }

    /**
     * Redirect to appropriate dashboard based on user role
     */
    private void redirectToDashboard() {
        Intent intent;

        if (sessionManager.isAdmin()) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, StudentDashboardActivity.class);
        }

        // Clear back stack
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Save state before configuration change
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("email", etEmail.getText().toString());
        outState.putString("password", etPassword.getText().toString());
    }

    /**
     * Restore state after configuration change
     */
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            etEmail.setText(savedInstanceState.getString("email", ""));
            etPassword.setText(savedInstanceState.getString("password", ""));
        }
    }
}
