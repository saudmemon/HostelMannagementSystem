package com.example.hostelmannagementsystem.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.hostelmannagementsystem.R;
import com.example.hostelmannagementsystem.database.DatabaseHelper;
import com.example.hostelmannagementsystem.models.Complaint;
import com.example.hostelmannagementsystem.utils.ThemeManager;

import java.io.File;

/**
 * ComplaintDetailActivity
 * 
 * Displays detailed information about a specific complaint.
 * Admins can update status or delete the complaint from this screen.
 * 
 * @author Student Project
 * @version 1.0
 */
public class ComplaintDetailActivity extends AppCompatActivity {

    // UI Components
    private Toolbar toolbar;
    private TextView tvComplaintId, tvTitle, tvDescription;
    private TextView tvCategory, tvStatus, tvDate;
    private TextView tvStudentName, tvRoomNumber;
    private ImageView ivComplaintImage, ivCategoryIcon;
    private CardView cardImage;
    private View statusIndicator;

    // Data
    private Complaint complaint;
    private boolean isAdmin;

    // Helpers
    private DatabaseHelper databaseHelper;
    private ThemeManager themeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        themeManager = new ThemeManager(this);
        themeManager.applyTheme();

        setContentView(R.layout.activity_complaint_detail);

        // Initialize database helper
        databaseHelper = DatabaseHelper.getInstance(this);

        // Get data from intent
        if (getIntent().hasExtra("complaint")) {
            complaint = (Complaint) getIntent().getSerializableExtra("complaint");
        }
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        if (complaint == null) {
            Toast.makeText(this, "Error loading complaint details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initializeViews();

        // Setup toolbar
        setupToolbar();

        // Display complaint data
        displayComplaintData();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvComplaintId = findViewById(R.id.tvComplaintId);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvCategory = findViewById(R.id.tvCategory);
        tvStatus = findViewById(R.id.tvStatus);
        tvDate = findViewById(R.id.tvDate);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvRoomNumber = findViewById(R.id.tvRoomNumber);
        ivComplaintImage = findViewById(R.id.ivComplaintImage);
        ivCategoryIcon = findViewById(R.id.ivCategoryIcon);
        cardImage = findViewById(R.id.cardImage);
        statusIndicator = findViewById(R.id.statusIndicator);
    }

    /**
     * Setup toolbar with back button
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Complaint Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    /**
     * Display complaint data in views
     */
    private void displayComplaintData() {
        // Set text values
        tvComplaintId.setText(complaint.getComplaintId());
        tvTitle.setText(complaint.getTitle());
        tvDescription.setText(complaint.getDescription());
        tvCategory.setText(complaint.getCategory());
        tvStatus.setText(complaint.getStatus());
        tvDate.setText(complaint.getDateSubmitted());
        tvStudentName.setText(complaint.getStudentName());
        tvRoomNumber.setText("Room: " + complaint.getRoomNumber());

        // Set category icon
        setCategoryIcon(complaint.getCategory());

        // Set status color
        setStatusColor(complaint.getStatus());

        // Display image if available
        displayComplaintImage();
    }

    /**
     * Set category icon based on category type
     */
    private void setCategoryIcon(String category) {
        if (ivCategoryIcon == null)
            return;

        int iconResId;
        switch (category) {
            case "Electricity":
                iconResId = R.drawable.ic_electricity;
                break;
            case "Water":
                iconResId = R.drawable.ic_water;
                break;
            case "Cleanliness":
                iconResId = R.drawable.ic_cleanliness;
                break;
            case "Internet":
                iconResId = R.drawable.ic_internet;
                break;
            default:
                iconResId = R.drawable.ic_complaint;
                break;
        }
        ivCategoryIcon.setImageResource(iconResId);
    }

    /**
     * Set status indicator color
     */
    private void setStatusColor(String status) {
        int color;

        switch (status) {
            case "Pending":
                color = getResources().getColor(android.R.color.holo_orange_dark);
                break;
            case "In Progress":
                color = getResources().getColor(android.R.color.holo_blue_dark);
                break;
            case "Resolved":
                color = getResources().getColor(android.R.color.holo_green_dark);
                break;
            default:
                color = getResources().getColor(android.R.color.darker_gray);
                break;
        }

        tvStatus.setTextColor(color);
        if (statusIndicator != null) {
            statusIndicator.setBackgroundColor(color);
        }
    }

    /**
     * Display complaint image if available
     */
    private void displayComplaintImage() {
        if (complaint.hasImage()) {
            File imageFile = new File(complaint.getImagePath());
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(complaint.getImagePath());
                ivComplaintImage.setImageBitmap(bitmap);
                if (cardImage != null)
                    cardImage.setVisibility(View.VISIBLE);
            } else {
                if (cardImage != null)
                    cardImage.setVisibility(View.GONE);
            }
        } else {
            if (cardImage != null)
                cardImage.setVisibility(View.GONE);
        }
    }

    /**
     * Create options menu (only for admin)
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (isAdmin) {
            getMenuInflater().inflate(R.menu.menu_detail_admin, menu);
        }
        return true;
    }

    /**
     * Handle options menu item selection
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_update_status) {
            showUpdateStatusDialog();
            return true;
        } else if (itemId == R.id.menu_delete) {
            showDeleteConfirmation();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Show dialog to update complaint status (Admin only)
     */
    private void showUpdateStatusDialog() {
        String[] statuses = { "Pending", "In Progress", "Resolved" };
        int currentIndex = 0;

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(complaint.getStatus())) {
                currentIndex = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Update Status")
                .setSingleChoiceItems(statuses, currentIndex, null)
                .setPositiveButton("Update", (dialog, which) -> {
                    int selectedIndex = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
                    String newStatus = statuses[selectedIndex];

                    // Update in database
                    int result = databaseHelper.updateComplaintStatus(complaint.getId(), newStatus);

                    if (result > 0) {
                        complaint.setStatus(newStatus);
                        tvStatus.setText(newStatus);
                        setStatusColor(newStatus);

                        Toast.makeText(this, "Status updated to: " + newStatus,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to update status",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Show delete confirmation dialog (Admin only)
     */
    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Complaint")
                .setMessage("Are you sure you want to delete this complaint?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int result = databaseHelper.deleteComplaint(complaint.getId());

                    if (result > 0) {
                        Toast.makeText(this, "Complaint deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete complaint",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Save state before configuration change
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("complaint", complaint);
        outState.putBoolean("isAdmin", isAdmin);
    }

    /**
     * Restore state after configuration change
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            complaint = (Complaint) savedInstanceState.getSerializable("complaint");
            isAdmin = savedInstanceState.getBoolean("isAdmin", false);
            if (complaint != null) {
                displayComplaintData();
            }
        }
    }
}
