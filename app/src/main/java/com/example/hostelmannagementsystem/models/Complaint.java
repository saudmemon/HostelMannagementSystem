package com.example.hostelmannagementsystem.models;

import java.io.Serializable;

/**
 * Complaint Model Class
 * 
 * This class represents a hostel complaint submitted by a student.
 * Implements Serializable to allow passing between activities via Intent.
 * 
 * @author Student Project
 * @version 1.0
 */
public class Complaint implements Serializable {

    // Primary key - unique identifier for each complaint
    private int id;

    // Auto-generated complaint ID (e.g., "CMP-001")
    private String complaintId;

    // Foreign key - ID of the user who submitted the complaint
    private int userId;

    // Name of the student who submitted (for display purposes)
    private String studentName;

    // Complaint title/subject
    private String title;

    // Detailed description of the complaint
    private String description;

    // Category: Electricity, Water, Cleanliness, Internet
    private String category;

    // Status: Pending, In Progress, Resolved
    private String status;

    // Optional image path (stored as file path)
    private String imagePath;

    // Date when complaint was submitted (stored as string for simplicity)
    private String dateSubmitted;

    // Room number of the student
    private String roomNumber;

    /**
     * Default constructor
     */
    public Complaint() {
    }

    /**
     * Full parameterized constructor
     */
    public Complaint(int id, String complaintId, int userId, String studentName,
            String title, String description, String category, String status,
            String imagePath, String dateSubmitted, String roomNumber) {
        this.id = id;
        this.complaintId = complaintId;
        this.userId = userId;
        this.studentName = studentName;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.imagePath = imagePath;
        this.dateSubmitted = dateSubmitted;
        this.roomNumber = roomNumber;
    }

    /**
     * Constructor for creating new complaint (without ID - will be auto-generated)
     */
    public Complaint(String complaintId, int userId, String studentName,
            String title, String description, String category,
            String imagePath, String dateSubmitted, String roomNumber) {
        this.complaintId = complaintId;
        this.userId = userId;
        this.studentName = studentName;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = "Pending"; // Default status
        this.imagePath = imagePath;
        this.dateSubmitted = dateSubmitted;
        this.roomNumber = roomNumber;
    }

    // ==================== GETTER METHODS ====================

    public int getId() {
        return id;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public int getUserId() {
        return userId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getStatus() {
        return status;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getDateSubmitted() {
        return dateSubmitted;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    // ==================== SETTER METHODS ====================

    public void setId(int id) {
        this.id = id;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setDateSubmitted(String dateSubmitted) {
        this.dateSubmitted = dateSubmitted;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    /**
     * Check if complaint is pending
     */
    public boolean isPending() {
        return "Pending".equalsIgnoreCase(status);
    }

    /**
     * Check if complaint is in progress
     */
    public boolean isInProgress() {
        return "In Progress".equalsIgnoreCase(status);
    }

    /**
     * Check if complaint is resolved
     */
    public boolean isResolved() {
        return "Resolved".equalsIgnoreCase(status);
    }

    /**
     * Check if complaint has an attached image
     */
    public boolean hasImage() {
        return imagePath != null && !imagePath.isEmpty();
    }

    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId='" + complaintId + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
