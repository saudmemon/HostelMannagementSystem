package com.example.hostelmannagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hostelmannagementsystem.R;
import com.example.hostelmannagementsystem.database.DatabaseHelper;
import com.example.hostelmannagementsystem.models.User;
import com.example.hostelmannagementsystem.utils.ThemeManager;

/**
 * RegisterActivity
 * 
 * Handles new user registration for the app.
 * Collects user details and stores them in SQLite database.
 * 
 * @author Student Project
 * @version 1.0
 */
public class RegisterActivity extends AppCompatActivity {

    // UI Components
    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private EditText etRoomNumber, etPhone;
    private Spinner spinnerRole;
    private Button btnRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;

    // Database helper
    private DatabaseHelper databaseHelper;
    private ThemeManager themeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        themeManager = new ThemeManager(this);
        themeManager.applyTheme();

        setContentView(R.layout.activity_register);

        // Initialize database helper
        databaseHelper = DatabaseHelper.getInstance(this);

        // Initialize UI components
        initializeViews();

        // Setup spinner
        setupRoleSpinner();

        // Set up click listeners
        setupClickListeners();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etRoomNumber = findViewById(R.id.etRoomNumber);
        etPhone = findViewById(R.id.etPhone);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);

        // Hide progress bar initially
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    /**
     * Setup role selection spinner
     */
    private void setupRoleSpinner() {
        String[] roles = { "Student", "Admin" };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
    }

    /**
     * Set up click listeners
     */
    private void setupClickListeners() {
        // Register button click
        btnRegister.setOnClickListener(v -> attemptRegistration());

        // Login link click
        tvLogin.setOnClickListener(v -> {
            // Go back to login screen
            finish();
        });
    }

    /**
     * Attempt to register new user
     */
    private void attemptRegistration() {
        // Get input values
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String roomNumber = etRoomNumber.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();

        // Validate inputs
        if (!validateInputs(name, email, password, confirmPassword, roomNumber, phone)) {
            return;
        }

        // Check if email already exists
        if (databaseHelper.isEmailExists(email)) {
            etEmail.setError("Email already registered");
            etEmail.requestFocus();
            return;
        }

        // Show progress
        showProgress(true);

        // Create user object
        User user = new User(name, email, password, role, roomNumber, phone);

        // Insert into database
        long result = databaseHelper.registerUser(user);

        showProgress(false);

        if (result > 0) {
            // Registration successful
            Toast.makeText(this, "Registration successful! Please login.",
                    Toast.LENGTH_LONG).show();

            // Go back to login screen
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            // Registration failed
            Toast.makeText(this, "Registration failed. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Validate all user inputs
     * 
     * @return true if all inputs are valid
     */
    private boolean validateInputs(String name, String email, String password,
            String confirmPassword, String roomNumber, String phone) {
        // Check name
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return false;
        }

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

        // Check confirm password
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return false;
        }

        // Check room number
        if (TextUtils.isEmpty(roomNumber)) {
            etRoomNumber.setError("Room number is required");
            etRoomNumber.requestFocus();
            return false;
        }

        // Check phone
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return false;
        }

        if (phone.length() < 10) {
            etPhone.setError("Please enter a valid phone number");
            etPhone.requestFocus();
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
        btnRegister.setEnabled(!show);
    }

    /**
     * Save state before configuration change
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("name", etName.getText().toString());
        outState.putString("email", etEmail.getText().toString());
        outState.putString("roomNumber", etRoomNumber.getText().toString());
        outState.putString("phone", etPhone.getText().toString());
        outState.putInt("rolePosition", spinnerRole.getSelectedItemPosition());
    }

    /**
     * Restore state after configuration change
     */
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            etName.setText(savedInstanceState.getString("name", ""));
            etEmail.setText(savedInstanceState.getString("email", ""));
            etRoomNumber.setText(savedInstanceState.getString("roomNumber", ""));
            etPhone.setText(savedInstanceState.getString("phone", ""));
            spinnerRole.setSelection(savedInstanceState.getInt("rolePosition", 0));
        }
    }
}
