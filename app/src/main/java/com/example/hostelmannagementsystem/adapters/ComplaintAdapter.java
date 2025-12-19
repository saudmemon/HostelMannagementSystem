package com.example.hostelmannagementsystem.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hostelmannagementsystem.R;
import com.example.hostelmannagementsystem.models.Complaint;

import java.util.ArrayList;
import java.util.List;

/**
 * ComplaintAdapter Class
 * 
 * Custom RecyclerView Adapter for displaying complaint items in a list.
 * Handles efficient data binding and click events for complaint items.
 * Supports context menu for admin actions.
 * 
 * @author Student Project
 * @version 1.0
 */
public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {

    // List of complaints to display
    private List<Complaint> complaintList;

    // Original list for filtering
    private List<Complaint> complaintListFull;

    // Context for inflating layouts and accessing resources
    private Context context;

    // Click listener interface for handling item clicks
    private OnComplaintClickListener clickListener;

    // Flag to determine if user is admin (for context menu)
    private boolean isAdminMode = false;

    // Currently selected complaint position (for context menu)
    private int selectedPosition = -1;

    /**
     * Interface for handling complaint item clicks
     */
    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint, int position);

        void onComplaintLongClick(Complaint complaint, int position);
    }

    /**
     * Constructor
     * 
     * @param context    Activity context
     * @param complaints List of complaints to display
     * @param listener   Click listener for handling item clicks
     */
    public ComplaintAdapter(Context context, List<Complaint> complaints,
            OnComplaintClickListener listener) {
        this.context = context;
        this.complaintList = complaints;
        this.complaintListFull = new ArrayList<>(complaints);
        this.clickListener = listener;
    }

    /**
     * Set admin mode for context menu options
     * 
     * @param isAdmin true if user is admin
     */
    public void setAdminMode(boolean isAdmin) {
        this.isAdminMode = isAdmin;
    }

    /**
     * Get selected complaint position
     * 
     * @return Position of selected item
     */
    public int getSelectedPosition() {
        return selectedPosition;
    }

    /**
     * Get complaint at specific position
     * 
     * @param position Position in list
     * @return Complaint at that position
     */
    public Complaint getComplaintAt(int position) {
        if (position >= 0 && position < complaintList.size()) {
            return complaintList.get(position);
        }
        return null;
    }

    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_complaint, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        // Get current complaint
        Complaint complaint = complaintList.get(position);

        // Bind data to views
        holder.bind(complaint, position);
    }

    @Override
    public int getItemCount() {
        return complaintList != null ? complaintList.size() : 0;
    }

    /**
     * Update the complaint list and refresh the adapter
     * 
     * @param newComplaints New list of complaints
     */
    public void updateList(List<Complaint> newComplaints) {
        this.complaintList = newComplaints;
        this.complaintListFull = new ArrayList<>(newComplaints);
        notifyDataSetChanged();
    }

    /**
     * Filter complaints by category
     * 
     * @param category Category to filter by (or "All" for no filter)
     */
    public void filterByCategory(String category) {
        complaintList = new ArrayList<>();

        if (category.equals("All")) {
            complaintList.addAll(complaintListFull);
        } else {
            for (Complaint complaint : complaintListFull) {
                if (complaint.getCategory().equalsIgnoreCase(category)) {
                    complaintList.add(complaint);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Filter complaints by status
     * 
     * @param status Status to filter by (or "All" for no filter)
     */
    public void filterByStatus(String status) {
        complaintList = new ArrayList<>();

        if (status.equals("All")) {
            complaintList.addAll(complaintListFull);
        } else {
            for (Complaint complaint : complaintListFull) {
                if (complaint.getStatus().equalsIgnoreCase(status)) {
                    complaintList.add(complaint);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * ViewHolder class for complaint items
     * Holds references to all views in the item layout
     */
    public class ComplaintViewHolder extends RecyclerView.ViewHolder
            implements View.OnCreateContextMenuListener {

        // Views in the item layout
        private CardView cardView;
        private TextView tvComplaintId;
        private TextView tvTitle;
        private TextView tvCategory;
        private TextView tvStatus;
        private TextView tvDate;
        private TextView tvStudentName;
        private ImageView ivCategoryIcon;
        private View statusIndicator;

        /**
         * ViewHolder constructor
         * 
         * @param itemView Item view from layout inflater
         */
        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);

            // Find all views by ID
            cardView = itemView.findViewById(R.id.cardComplaint);
            tvComplaintId = itemView.findViewById(R.id.tvComplaintId);
            tvTitle = itemView.findViewById(R.id.tvComplaintTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);

            // Set click listener for the item
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onComplaintClick(complaintList.get(position), position);
                }
            });

            // Set long click listener for context menu
            itemView.setOnLongClickListener(v -> {
                selectedPosition = getAdapterPosition();
                if (clickListener != null && selectedPosition != RecyclerView.NO_POSITION) {
                    clickListener.onComplaintLongClick(complaintList.get(selectedPosition),
                            selectedPosition);
                }
                return false; // Return false to allow context menu to show
            });

            // Register for context menu
            itemView.setOnCreateContextMenuListener(this);
        }

        /**
         * Bind complaint data to views
         * 
         * @param complaint Complaint object to bind
         * @param position  Position in the list
         */
        public void bind(Complaint complaint, int position) {
            // Set text values
            tvComplaintId.setText(complaint.getComplaintId());
            tvTitle.setText(complaint.getTitle());
            tvCategory.setText(complaint.getCategory());
            tvStatus.setText(complaint.getStatus());
            tvDate.setText(complaint.getDateSubmitted());

            // Set student name if available
            if (tvStudentName != null) {
                tvStudentName.setText(complaint.getStudentName());
            }

            // Set category icon based on category type
            setCategoryIcon(complaint.getCategory());

            // Set status indicator color
            setStatusColor(complaint.getStatus());
        }

        /**
         * Set category icon based on category type
         * 
         * @param category Category string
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
         * Set status indicator color based on status
         * 
         * @param status Status string
         */
        private void setStatusColor(String status) {
            int color;
            int textColor;

            switch (status) {
                case "Pending":
                    color = Color.parseColor("#FFA500"); // Orange
                    textColor = Color.parseColor("#FFA500");
                    break;
                case "In Progress":
                    color = Color.parseColor("#2196F3"); // Blue
                    textColor = Color.parseColor("#2196F3");
                    break;
                case "Resolved":
                    color = Color.parseColor("#4CAF50"); // Green
                    textColor = Color.parseColor("#4CAF50");
                    break;
                default:
                    color = Color.parseColor("#9E9E9E"); // Gray
                    textColor = Color.parseColor("#9E9E9E");
                    break;
            }

            // Set status text color
            tvStatus.setTextColor(textColor);

            // Set status indicator background color
            if (statusIndicator != null) {
                statusIndicator.setBackgroundColor(color);
            }
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v,
                ContextMenu.ContextMenuInfo menuInfo) {
            // Context menu will be created by the Activity
            // This just marks the view as having a context menu
        }
    }
}
