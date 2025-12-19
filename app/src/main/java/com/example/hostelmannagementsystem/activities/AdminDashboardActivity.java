package com.example.hostelmannagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hostelmannagementsystem.R;
import com.example.hostelmannagementsystem.adapters.ComplaintAdapter;
import com.example.hostelmannagementsystem.database.DatabaseHelper;
import com.example.hostelmannagementsystem.models.Complaint;
import com.example.hostelmannagementsystem.utils.SessionManager;
import com.example.hostelmannagementsystem.utils.ThemeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * AdminDashboardActivity
 * 
 * Main dashboard for administrators to manage all student complaints.
 * Features:
 * - View all complaints
 * - Filter by category and status
 * - Update complaint status
 * - Delete complaints
 * - View statistics
 * 
 * @author Student Project
 * @version 1.0
 */
public class AdminDashboardActivity extends AppCompatActivity
        implements ComplaintAdapter.OnComplaintClickListener {

    // UI Components
    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private Spinner spinnerCategory, spinnerStatus;
    private TextView tvWelcome;
    private View viewNoComplaints;
    private TextView tvTotalCount, tvPendingCount, tvInProgressCount, tvResolvedCount;

    // Adapter and data
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList;
    private List<Complaint> filteredList;

    // Helpers
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private ThemeManager themeManager;

    // Filter values
    private String selectedCategory = "All";
    private String selectedStatus = "All";

    // Selected complaint for context menu
    private Complaint selectedComplaint;
    private int selectedPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        themeManager = new ThemeManager(this);
        themeManager.applyTheme();

        setContentView(R.layout.activity_admin_dashboard);

        // Initialize helpers
        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        // Check if user is logged in and is admin
        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            redirectToLogin();
            return;
        }

        // Initialize views
        initializeViews();

        // Setup toolbar
        setupToolbar();

        // Setup spinners
        setupSpinners();

        // Setup RecyclerView
        setupRecyclerView();

        // Load complaints
        loadComplaints();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recyclerViewComplaints);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        tvWelcome = findViewById(R.id.tvWelcome);
        viewNoComplaints = findViewById(R.id.tvNoComplaints);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvInProgressCount = findViewById(R.id.tvInProgressCount);
        tvResolvedCount = findViewById(R.id.tvResolvedCount);

        // Set welcome message
        if (tvWelcome != null) {
            tvWelcome.setText("Welcome, Admin");
        }
    }

    /**
     * Setup toolbar with title
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
        }
    }

    /**
     * Setup filter spinners
     */
    private void setupSpinners() {
        // Category spinner
        String[] categories = { "All", "Electricity", "Water", "Cleanliness", "Internet" };
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = categories[position];
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Status spinner
        String[] statuses = { "All", "Pending", "In Progress", "Resolved" };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedStatus = statuses[position];
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    /**
     * Setup RecyclerView with adapter
     */
    private void setupRecyclerView() {
        filteredList = new ArrayList<>();
        adapter = new ComplaintAdapter(this, filteredList, this);
        adapter.setAdminMode(true); // Admin mode

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Register for context menu
        registerForContextMenu(recyclerView);
    }

    /**
     * Load all complaints from database
     */
    private void loadComplaints() {
        complaintList = databaseHelper.getAllComplaints();
        applyFilters();
        updateStatistics();
    }

    /**
     * Apply category and status filters
     */
    private void applyFilters() {
        if (complaintList == null)
            return;

        filteredList = new ArrayList<>();

        for (Complaint complaint : complaintList) {
            boolean matchesCategory = selectedCategory.equals("All") ||
                    complaint.getCategory().equals(selectedCategory);
            boolean matchesStatus = selectedStatus.equals("All") ||
                    complaint.getStatus().equals(selectedStatus);

            if (matchesCategory && matchesStatus) {
                filteredList.add(complaint);
            }
        }

        // Update adapter
        adapter.updateList(filteredList);

        // Show/hide no complaints message
        if (viewNoComplaints != null) {
            viewNoComplaints.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        recyclerView.setVisibility(filteredList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /**
     * Update complaint statistics
     */
    private void updateStatistics() {
        int total = complaintList.size();
        int pending = 0;
        int inProgress = 0;
        int resolved = 0;

        for (Complaint complaint : complaintList) {
            switch (complaint.getStatus()) {
                case "Pending":
                    pending++;
                    break;
                case "In Progress":
                    inProgress++;
                    break;
                case "Resolved":
                    resolved++;
                    break;
            }
        }

        if (tvTotalCount != null)
            tvTotalCount.setText(String.valueOf(total));
        if (tvPendingCount != null)
            tvPendingCount.setText(String.valueOf(pending));
        if (tvInProgressCount != null)
            tvInProgressCount.setText(String.valueOf(inProgress));
        if (tvResolvedCount != null)
            tvResolvedCount.setText(String.valueOf(resolved));
    }

    /**
     * Handle complaint item click - open detail view
     */
    @Override
    public void onComplaintClick(Complaint complaint, int position) {
        Intent intent = new Intent(this, ComplaintDetailActivity.class);
        intent.putExtra("complaint", complaint);
        intent.putExtra("isAdmin", true);
        startActivity(intent);
    }

    /**
     * Handle complaint item long click - show context menu
     */
    @Override
    public void onComplaintLongClick(Complaint complaint, int position) {
        selectedComplaint = complaint;
        selectedPosition = position;
    }

    /**
     * Create context menu for complaint items
     */
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
            ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu_admin, menu);
        menu.setHeaderTitle("Admin Actions");
    }

    /**
     * Handle context menu item selection
     */
    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (selectedComplaint == null) {
            return super.onContextItemSelected(item);
        }

        if (itemId == R.id.menu_view_details) {
            // View complaint details
            Intent intent = new Intent(this, ComplaintDetailActivity.class);
            intent.putExtra("complaint", selectedComplaint);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
            return true;

        } else if (itemId == R.id.menu_update_status) {
            // Show status update dialog
            showUpdateStatusDialog(selectedComplaint);
            return true;

        } else if (itemId == R.id.menu_delete) {
            // Show delete confirmation
            showDeleteConfirmation(selectedComplaint);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    /**
     * Show dialog to update complaint status
     */
    private void showUpdateStatusDialog(Complaint complaint) {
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
                        Toast.makeText(this, "Status updated to: " + newStatus,
                                Toast.LENGTH_SHORT).show();
                        loadComplaints(); // Refresh list
                    } else {
                        Toast.makeText(this, "Failed to update status",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Show delete confirmation dialog
     */
    private void showDeleteConfirmation(Complaint complaint) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Complaint")
                .setMessage("Are you sure you want to delete complaint " +
                        complaint.getComplaintId() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int result = databaseHelper.deleteComplaint(complaint.getId());

                    if (result > 0) {
                        Toast.makeText(this, "Complaint deleted",
                                Toast.LENGTH_SHORT).show();
                        loadComplaints(); // Refresh list
                    } else {
                        Toast.makeText(this, "Failed to delete complaint",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Create options menu
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * Handle options menu item selection
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_theme) {
            showThemeDialog();
            return true;
        } else if (itemId == R.id.menu_logout) {
            showLogoutConfirmation();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Show theme selection dialog
     */
    private void showThemeDialog() {
        String[] themes = { "Light", "Dark", "System Default" };
        int currentTheme = themeManager.getTheme();

        new AlertDialog.Builder(this)
                .setTitle("Choose Theme")
                .setSingleChoiceItems(themes, currentTheme, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            themeManager.setLightTheme();
                            break;
                        case 1:
                            themeManager.setDarkTheme();
                            break;
                        case 2:
                            themeManager.setSystemTheme();
                            break;
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Show logout confirmation dialog
     */
    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    sessionManager.logout();
                    redirectToLogin();
                })
                .setNegativeButton("No", null)
                .show();
    }

    /**
     * Redirect to login screen
     */
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Refresh data when returning to this activity
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadComplaints();
    }

    /**
     * Save state before configuration change
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("selectedCategory", selectedCategory);
        outState.putString("selectedStatus", selectedStatus);
        if (recyclerView.getLayoutManager() != null) {
            outState.putInt("scrollPosition",
                    ((LinearLayoutManager) recyclerView.getLayoutManager())
                            .findFirstVisibleItemPosition());
        }
    }

    /**
     * Restore state after configuration change
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            selectedCategory = savedInstanceState.getString("selectedCategory", "All");
            selectedStatus = savedInstanceState.getString("selectedStatus", "All");

            // Restore spinner positions
            String[] categories = { "All", "Electricity", "Water", "Cleanliness", "Internet" };
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(selectedCategory)) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }

            String[] statuses = { "All", "Pending", "In Progress", "Resolved" };
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equals(selectedStatus)) {
                    spinnerStatus.setSelection(i);
                    break;
                }
            }

            int scrollPosition = savedInstanceState.getInt("scrollPosition", 0);
            recyclerView.scrollToPosition(scrollPosition);
        }
    }
}
