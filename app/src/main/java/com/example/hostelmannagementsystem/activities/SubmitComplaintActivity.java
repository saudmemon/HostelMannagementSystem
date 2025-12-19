package com.example.hostelmannagementsystem.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.hostelmannagementsystem.R;
import com.example.hostelmannagementsystem.database.DatabaseHelper;
import com.example.hostelmannagementsystem.models.Complaint;
import com.example.hostelmannagementsystem.utils.SessionManager;
import com.example.hostelmannagementsystem.utils.ThemeManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * SubmitComplaintActivity
 * 
 * Allows students to submit new hostel complaints.
 * Features:
 * - Title and description input
 * - Category selection
 * - Optional image upload
 * - Auto-generated complaint ID
 * 
 * @author Student Project
 * @version 1.0
 */
public class SubmitComplaintActivity extends AppCompatActivity {

    // Permission request code
    private static final int PERMISSION_REQUEST_CODE = 100;

    // UI Components
    private Toolbar toolbar;
    private EditText etTitle, etDescription;
    private Spinner spinnerCategory;
    private ImageView ivComplaintImage;
    private Button btnSelectImage, btnRemoveImage, btnSubmit;
    private ProgressBar progressBar;

    // Helpers
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private ThemeManager themeManager;

    // Selected image path
    private String selectedImagePath = "";
    private Uri selectedImageUri;

    // Activity result launcher for image picker
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        themeManager = new ThemeManager(this);
        themeManager.applyTheme();

        setContentView(R.layout.activity_submit_complaint);

        // Initialize helpers
        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        // Initialize image picker launcher
        setupImagePickerLauncher();

        // Initialize views
        initializeViews();

        // Setup toolbar
        setupToolbar();

        // Setup category spinner
        setupCategorySpinner();

        // Setup click listeners
        setupClickListeners();
    }

    /**
     * Setup activity result launcher for image selection
     */
    private void setupImagePickerLauncher() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            displaySelectedImage(selectedImageUri);
                        }
                    }
                });
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etTitle = findViewById(R.id.etComplaintTitle);
        etDescription = findViewById(R.id.etComplaintDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        ivComplaintImage = findViewById(R.id.ivComplaintImage);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnRemoveImage = findViewById(R.id.btnRemoveImage);
        btnSubmit = findViewById(R.id.btnSubmitComplaint);
        progressBar = findViewById(R.id.progressBar);

        // Hide progress bar and remove button initially
        if (progressBar != null)
            progressBar.setVisibility(View.GONE);
        if (btnRemoveImage != null)
            btnRemoveImage.setVisibility(View.GONE);
    }

    /**
     * Setup toolbar with back button
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Submit Complaint");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    /**
     * Setup category selection spinner
     */
    private void setupCategorySpinner() {
        String[] categories = { "Electricity", "Water", "Cleanliness", "Internet" };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        // Select image button
        btnSelectImage.setOnClickListener(v -> {
            if (checkPermission()) {
                openImagePicker();
            } else {
                requestPermission();
            }
        });

        // Remove image button
        if (btnRemoveImage != null) {
            btnRemoveImage.setOnClickListener(v -> {
                selectedImagePath = "";
                selectedImageUri = null;
                ivComplaintImage.setImageResource(R.drawable.ic_add_image);
                btnRemoveImage.setVisibility(View.GONE);
            });
        }

        // Submit button
        btnSubmit.setOnClickListener(v -> submitComplaint());
    }

    /**
     * Check if storage permission is granted
     */
    private boolean checkPermission() {
        // For Android 13+ (API 33+), we need READ_MEDIA_IMAGES
        // For older versions, we need READ_EXTERNAL_STORAGE
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    /**
     * Request storage permission
     */
    private void requestPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[] { Manifest.permission.READ_MEDIA_IMAGES },
                    PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[] { Manifest.permission.READ_EXTERNAL_STORAGE },
                    PERMISSION_REQUEST_CODE);
        }
    }

    /**
     * Handle permission result
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission denied. Cannot select image.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Open gallery for image selection
     */
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    /**
     * Display selected image in ImageView
     */
    private void displaySelectedImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ivComplaintImage.setImageBitmap(bitmap);

            // Save image to app's private storage
            selectedImagePath = saveImageToStorage(bitmap);

            // Show remove button
            if (btnRemoveImage != null) {
                btnRemoveImage.setVisibility(View.VISIBLE);
            }

            if (inputStream != null) {
                inputStream.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Save image to app's internal storage
     */
    private String saveImageToStorage(Bitmap bitmap) {
        String fileName = "complaint_" + System.currentTimeMillis() + ".jpg";
        File file = new File(getFilesDir(), fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * Submit the complaint
     */
    private void submitComplaint() {
        // Get input values
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Validate inputs
        if (!validateInputs(title, description)) {
            return;
        }

        // Show progress
        showProgress(true);

        // Generate complaint ID
        String complaintId = databaseHelper.generateComplaintId();

        // Get current date
        String dateSubmitted = new SimpleDateFormat("yyyy-MM-dd HH:mm",
                Locale.getDefault()).format(new Date());

        // Create complaint object
        Complaint complaint = new Complaint(
                complaintId,
                sessionManager.getUserId(),
                sessionManager.getUserName(),
                title,
                description,
                category,
                selectedImagePath,
                dateSubmitted,
                sessionManager.getUserRoom());

        // Insert into database
        long result = databaseHelper.insertComplaint(complaint);

        showProgress(false);

        if (result > 0) {
            Toast.makeText(this, "Complaint submitted successfully!\nID: " + complaintId,
                    Toast.LENGTH_LONG).show();

            // Go back to dashboard
            finish();
        } else {
            Toast.makeText(this, "Failed to submit complaint. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Validate form inputs
     */
    private boolean validateInputs(String title, String description) {
        // Check title
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return false;
        }

        if (title.length() < 5) {
            etTitle.setError("Title must be at least 5 characters");
            etTitle.requestFocus();
            return false;
        }

        // Check description
        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description is required");
            etDescription.requestFocus();
            return false;
        }

        if (description.length() < 10) {
            etDescription.setError("Description must be at least 10 characters");
            etDescription.requestFocus();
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
        btnSubmit.setEnabled(!show);
    }

    /**
     * Save state before configuration change
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("title", etTitle.getText().toString());
        outState.putString("description", etDescription.getText().toString());
        outState.putInt("categoryPosition", spinnerCategory.getSelectedItemPosition());
        outState.putString("imagePath", selectedImagePath);
    }

    /**
     * Restore state after configuration change
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            etTitle.setText(savedInstanceState.getString("title", ""));
            etDescription.setText(savedInstanceState.getString("description", ""));
            spinnerCategory.setSelection(savedInstanceState.getInt("categoryPosition", 0));

            selectedImagePath = savedInstanceState.getString("imagePath", "");
            if (!TextUtils.isEmpty(selectedImagePath)) {
                File imageFile = new File(selectedImagePath);
                if (imageFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(selectedImagePath);
                    ivComplaintImage.setImageBitmap(bitmap);
                    if (btnRemoveImage != null) {
                        btnRemoveImage.setVisibility(View.VISIBLE);
                    }
                }
            }
        }
    }
}
