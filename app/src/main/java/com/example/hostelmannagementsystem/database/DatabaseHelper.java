package com.example.hostelmannagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.hostelmannagementsystem.models.Complaint;
import com.example.hostelmannagementsystem.models.User;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper Class
 * 
 * This class manages all SQLite database operations for the Hostel Management
 * System.
 * It handles CRUD operations for Users and Complaints tables.
 * 
 * Extends SQLiteOpenHelper to manage database creation and version management.
 * 
 * @author Student Project
 * @version 1.0
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ==================== DATABASE INFO ====================

    // Database name
    private static final String DATABASE_NAME = "hostel_management.db";

    // Database version - increment when schema changes
    private static final int DATABASE_VERSION = 1;

    // ==================== USERS TABLE ====================

    // Table name for users
    public static final String TABLE_USERS = "users";

    // Column names for users table
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_ROLE = "role";
    public static final String COLUMN_USER_ROOM = "room_number";
    public static final String COLUMN_USER_PHONE = "phone";

    // SQL query to create users table
    private static final String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
            COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_USER_NAME + " TEXT NOT NULL, " +
            COLUMN_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
            COLUMN_USER_PASSWORD + " TEXT NOT NULL, " +
            COLUMN_USER_ROLE + " TEXT NOT NULL, " +
            COLUMN_USER_ROOM + " TEXT, " +
            COLUMN_USER_PHONE + " TEXT" +
            ")";

    // ==================== COMPLAINTS TABLE ====================

    // Table name for complaints
    public static final String TABLE_COMPLAINTS = "complaints";

    // Column names for complaints table
    public static final String COLUMN_COMPLAINT_ID = "id";
    public static final String COLUMN_COMPLAINT_ID_STRING = "complaint_id";
    public static final String COLUMN_COMPLAINT_USER_ID = "user_id";
    public static final String COLUMN_COMPLAINT_STUDENT_NAME = "student_name";
    public static final String COLUMN_COMPLAINT_TITLE = "title";
    public static final String COLUMN_COMPLAINT_DESCRIPTION = "description";
    public static final String COLUMN_COMPLAINT_CATEGORY = "category";
    public static final String COLUMN_COMPLAINT_STATUS = "status";
    public static final String COLUMN_COMPLAINT_IMAGE = "image_path";
    public static final String COLUMN_COMPLAINT_DATE = "date_submitted";
    public static final String COLUMN_COMPLAINT_ROOM = "room_number";

    // SQL query to create complaints table
    private static final String CREATE_COMPLAINTS_TABLE = "CREATE TABLE " + TABLE_COMPLAINTS + " (" +
            COLUMN_COMPLAINT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_COMPLAINT_ID_STRING + " TEXT UNIQUE NOT NULL, " +
            COLUMN_COMPLAINT_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_COMPLAINT_STUDENT_NAME + " TEXT NOT NULL, " +
            COLUMN_COMPLAINT_TITLE + " TEXT NOT NULL, " +
            COLUMN_COMPLAINT_DESCRIPTION + " TEXT NOT NULL, " +
            COLUMN_COMPLAINT_CATEGORY + " TEXT NOT NULL, " +
            COLUMN_COMPLAINT_STATUS + " TEXT DEFAULT 'Pending', " +
            COLUMN_COMPLAINT_IMAGE + " TEXT, " +
            COLUMN_COMPLAINT_DATE + " TEXT NOT NULL, " +
            COLUMN_COMPLAINT_ROOM + " TEXT, " +
            "FOREIGN KEY(" + COLUMN_COMPLAINT_USER_ID + ") REFERENCES " +
            TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
            ")";

    // Singleton instance for database access
    private static DatabaseHelper instance;

    /**
     * Get singleton instance of DatabaseHelper
     * This ensures only one database connection exists throughout the app
     */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * Private constructor - use getInstance() to get database helper
     */
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called when database is created for the first time
     * Creates all tables and inserts default admin user
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tables
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_COMPLAINTS_TABLE);

        // Insert default admin user
        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USER_NAME, "Admin User");
        adminValues.put(COLUMN_USER_EMAIL, "admin@hostel.com");
        adminValues.put(COLUMN_USER_PASSWORD, "admin123");
        adminValues.put(COLUMN_USER_ROLE, "Admin");
        adminValues.put(COLUMN_USER_ROOM, "N/A");
        adminValues.put(COLUMN_USER_PHONE, "0000000000");
        db.insert(TABLE_USERS, null, adminValues);

        // Insert a sample student for testing
        ContentValues studentValues = new ContentValues();
        studentValues.put(COLUMN_USER_NAME, "John Student");
        studentValues.put(COLUMN_USER_EMAIL, "student@hostel.com");
        studentValues.put(COLUMN_USER_PASSWORD, "student123");
        studentValues.put(COLUMN_USER_ROLE, "Student");
        studentValues.put(COLUMN_USER_ROOM, "101");
        studentValues.put(COLUMN_USER_PHONE, "1234567890");
        db.insert(TABLE_USERS, null, studentValues);
    }

    /**
     * Called when database version is upgraded
     * Drops old tables and recreates them
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLAINTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // Create tables again
        onCreate(db);
    }

    // ==================== USER OPERATIONS ====================

    /**
     * Register a new user in the database
     * 
     * @param user User object to register
     * @return user ID if successful, -1 if failed
     */
    public long registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_ROLE, user.getRole());
        values.put(COLUMN_USER_ROOM, user.getRoomNumber());
        values.put(COLUMN_USER_PHONE, user.getPhone());

        // Insert row and return the ID
        long id = db.insert(TABLE_USERS, null, values);
        return id;
    }

    /**
     * Check if email already exists in database
     * 
     * @param email Email to check
     * @return true if email exists, false otherwise
     */
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                new String[] { COLUMN_USER_ID },
                COLUMN_USER_EMAIL + "=?",
                new String[] { email },
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    /**
     * Authenticate user with email and password
     * 
     * @param email    User's email
     * @param password User's password
     * @return User object if credentials are valid, null otherwise
     */
    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                null,
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[] { email, password },
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    /**
     * Get user by ID
     * 
     * @param userId User ID
     * @return User object or null if not found
     */
    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                null,
                COLUMN_USER_ID + "=?",
                new String[] { String.valueOf(userId) },
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    /**
     * Convert cursor row to User object
     */
    private User cursorToUser(Cursor cursor) {
        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)));
    }

    // ==================== COMPLAINT OPERATIONS ====================

    /**
     * Insert a new complaint into the database
     * 
     * @param complaint Complaint object to insert
     * @return complaint ID if successful, -1 if failed
     */
    public long insertComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLAINT_ID_STRING, complaint.getComplaintId());
        values.put(COLUMN_COMPLAINT_USER_ID, complaint.getUserId());
        values.put(COLUMN_COMPLAINT_STUDENT_NAME, complaint.getStudentName());
        values.put(COLUMN_COMPLAINT_TITLE, complaint.getTitle());
        values.put(COLUMN_COMPLAINT_DESCRIPTION, complaint.getDescription());
        values.put(COLUMN_COMPLAINT_CATEGORY, complaint.getCategory());
        values.put(COLUMN_COMPLAINT_STATUS, complaint.getStatus());
        values.put(COLUMN_COMPLAINT_IMAGE, complaint.getImagePath());
        values.put(COLUMN_COMPLAINT_DATE, complaint.getDateSubmitted());
        values.put(COLUMN_COMPLAINT_ROOM, complaint.getRoomNumber());

        return db.insert(TABLE_COMPLAINTS, null, values);
    }

    /**
     * Get all complaints from database
     * 
     * @return List of all complaints
     */
    public List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Order by date descending (newest first)
        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null, null, null, null, null,
                COLUMN_COMPLAINT_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return complaints;
    }

    /**
     * Get complaints for a specific user
     * 
     * @param userId User ID
     * @return List of complaints submitted by the user
     */
    public List<Complaint> getComplaintsByUserId(int userId) {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                COLUMN_COMPLAINT_USER_ID + "=?",
                new String[] { String.valueOf(userId) },
                null, null,
                COLUMN_COMPLAINT_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return complaints;
    }

    /**
     * Get complaints filtered by category
     * 
     * @param category Category to filter by
     * @return List of complaints in that category
     */
    public List<Complaint> getComplaintsByCategory(String category) {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                COLUMN_COMPLAINT_CATEGORY + "=?",
                new String[] { category },
                null, null,
                COLUMN_COMPLAINT_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return complaints;
    }

    /**
     * Get complaints filtered by status
     * 
     * @param status Status to filter by
     * @return List of complaints with that status
     */
    public List<Complaint> getComplaintsByStatus(String status) {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                COLUMN_COMPLAINT_STATUS + "=?",
                new String[] { status },
                null, null,
                COLUMN_COMPLAINT_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return complaints;
    }

    /**
     * Get complaints filtered by both category and status
     * 
     * @param category Category to filter by
     * @param status   Status to filter by
     * @return List of matching complaints
     */
    public List<Complaint> getComplaintsByCategoryAndStatus(String category, String status) {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                COLUMN_COMPLAINT_CATEGORY + "=? AND " + COLUMN_COMPLAINT_STATUS + "=?",
                new String[] { category, status },
                null, null,
                COLUMN_COMPLAINT_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return complaints;
    }

    /**
     * Get a single complaint by its ID
     * 
     * @param id Complaint ID (integer primary key)
     * @return Complaint object or null if not found
     */
    public Complaint getComplaintById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                COLUMN_COMPLAINT_ID + "=?",
                new String[] { String.valueOf(id) },
                null, null, null);

        Complaint complaint = null;
        if (cursor.moveToFirst()) {
            complaint = cursorToComplaint(cursor);
        }
        cursor.close();
        return complaint;
    }

    /**
     * Update complaint status
     * 
     * @param complaintId Complaint ID (primary key)
     * @param newStatus   New status value
     * @return Number of rows affected
     */
    public int updateComplaintStatus(int complaintId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLAINT_STATUS, newStatus);

        return db.update(TABLE_COMPLAINTS,
                values,
                COLUMN_COMPLAINT_ID + "=?",
                new String[] { String.valueOf(complaintId) });
    }

    /**
     * Delete a complaint from database
     * 
     * @param complaintId Complaint ID to delete
     * @return Number of rows deleted
     */
    public int deleteComplaint(int complaintId) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(TABLE_COMPLAINTS,
                COLUMN_COMPLAINT_ID + "=?",
                new String[] { String.valueOf(complaintId) });
    }

    /**
     * Generate next complaint ID
     * Format: CMP-XXX (e.g., CMP-001, CMP-002)
     * 
     * @return Generated complaint ID string
     */
    public String generateComplaintId() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Get the count of existing complaints
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_COMPLAINTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        // Generate ID with padding (CMP-001, CMP-002, etc.)
        return String.format("CMP-%03d", count + 1);
    }

    /**
     * Get count of complaints by status
     * Useful for dashboard statistics
     * 
     * @param status Status to count
     * @return Number of complaints with that status
     */
    public int getComplaintCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS +
                        " WHERE " + COLUMN_COMPLAINT_STATUS + "=?",
                new String[] { status });

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    /**
     * Get total complaint count
     * 
     * @return Total number of complaints
     */
    public int getTotalComplaintCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLAINTS, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    /**
     * Convert cursor row to Complaint object
     */
    private Complaint cursorToComplaint(Cursor cursor) {
        return new Complaint(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_ID_STRING)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_STUDENT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_ROOM)));
    }
}
