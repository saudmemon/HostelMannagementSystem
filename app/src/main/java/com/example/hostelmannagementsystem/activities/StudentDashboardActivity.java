package com.example.hostelmannagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * StudentDashboardActivity
 * 
 * Main dashboard for students to view and manage their complaints.
 * Features:
 * - View list of submitted complaints
 * - Submit new complaint
 * - View complaint details
 * - Theme switching
 * - Logout functionality
 * 
 * @author Student Project
 * @version 1.0
 */
public class StudentDashboardActivity extends AppCompatActivity
        implements ComplaintAdapter.OnComplaintClickListener {

    // UI Components
    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private FloatingActionButton fabAddComplaint;
    private TextView tvWelcome;
    private View viewNoComplaints;
    private TextView tvTotalCount, tvPendingCount, tvResolvedCount;

    // Adapter and data
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList;

    // Helpers
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private ThemeManager themeManager;

    // Selected complaint for context menu
    private Complaint selectedComplaint;
    private int selectedPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        themeManager = new ThemeManager(this);
        themeManager.applyTheme();

        setContentView(R.layout.activity_student_dashboard);

        // Initialize helpers
        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        // Initialize views
        initializeViews();

        // Setup toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup FAB
        setupFab();

        // Load complaints
        loadComplaints();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recyclerViewComplaints);
        fabAddComplaint = findViewById(R.id.fabAddComplaint);
        tvWelcome = findViewById(R.id.tvWelcome);
        viewNoComplaints = findViewById(R.id.tvNoComplaints);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvResolvedCount = findViewById(R.id.tvResolvedCount);

        // Set welcome message
        if (tvWelcome != null) {
            tvWelcome.setText("Welcome, " + sessionManager.getUserName());
        }
    }

    /**
     * Setup toolbar with title
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Complaints");
        }
    }

    /**
     * Setup RecyclerView with adapter
     */
    private void setupRecyclerView() {
        complaintList = new ArrayList<>();
        adapter = new ComplaintAdapter(this, complaintList, this);
        adapter.setAdminMode(false); // Student mode

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Register for context menu
        registerForContextMenu(recyclerView);
    }

    /**
     * Setup Floating Action Button
     */
    private void setupFab() {
        fabAddComplaint.setOnClickListener(v -> {
            Intent intent = new Intent(this, SubmitComplaintActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Load complaints from database
     */
    private void loadComplaints() {
        // Get complaints for current user
        int userId = sessionManager.getUserId();
        complaintList = databaseHelper.getComplaintsByUserId(userId);

        // Update adapter
        adapter.updateList(complaintList);

        // Update statistics
        updateStatistics();

        // Show/hide no complaints message
        if (viewNoComplaints != null) {
            viewNoComplaints.setVisibility(complaintList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        recyclerView.setVisibility(complaintList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /**
     * Update complaint statistics
     */
    private void updateStatistics() {
        int total = complaintList.size();
        int pending = 0;
        int resolved = 0;

        for (Complaint complaint : complaintList) {
            if (complaint.isPending()) {
                pending++;
            } else if (complaint.isResolved()) {
                resolved++;
            }
        }

        if (tvTotalCount != null)
            tvTotalCount.setText(String.valueOf(total));
        if (tvPendingCount != null)
            tvPendingCount.setText(String.valueOf(pending));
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
        intent.putExtra("isAdmin", false);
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
        getMenuInflater().inflate(R.menu.context_menu_student, menu);
        menu.setHeaderTitle("Complaint Options");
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
            intent.putExtra("isAdmin", false);
            startActivity(intent);
            return true;
        }

        return super.onContextItemSelected(item);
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
                    // Activity will be recreated due to theme change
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
        // Save scroll position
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
            int scrollPosition = savedInstanceState.getInt("scrollPosition", 0);
            recyclerView.scrollToPosition(scrollPosition);
        }
    }
}
