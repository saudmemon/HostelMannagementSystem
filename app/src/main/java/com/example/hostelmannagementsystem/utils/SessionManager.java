package com.example.hostelmannagementsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager Class
 * 
 * This class manages user login sessions using SharedPreferences.
 * It stores the login state, user ID, and user role for persistent login.
 * 
 * @author Student Project
 * @version 1.0
 */
public class SessionManager {

    // SharedPreferences file name
    private static final String PREF_NAME = "HostelAppSession";

    // SharedPreferences keys
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_ROLE = "userRole";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_ROOM = "userRoom";

    // SharedPreferences instance
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    // Context
    private Context context;

    /**
     * Constructor - initializes SharedPreferences
     * 
     * @param context Application context
     */
    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Create login session
     * Called when user successfully logs in
     * 
     * @param userId    User's ID from database
     * @param userRole  User's role (Student/Admin)
     * @param userName  User's name
     * @param userEmail User's email
     * @param userRoom  User's room number
     */
    public void createLoginSession(int userId, String userRole, String userName,
            String userEmail, String userRoom) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USER_ROLE, userRole);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_EMAIL, userEmail);
        editor.putString(KEY_USER_ROOM, userRoom);
        editor.apply(); // Use apply() for async saving
    }

    /**
     * Check if user is logged in
     * 
     * @return true if user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get logged in user's ID
     * 
     * @return User ID or -1 if not logged in
     */
    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get logged in user's role
     * 
     * @return User role (Student/Admin) or null if not logged in
     */
    public String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, null);
    }

    /**
     * Get logged in user's name
     * 
     * @return User name or null if not logged in
     */
    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, null);
    }

    /**
     * Get logged in user's email
     * 
     * @return User email or null if not logged in
     */
    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }

    /**
     * Get logged in user's room number
     * 
     * @return Room number or null if not logged in
     */
    public String getUserRoom() {
        return prefs.getString(KEY_USER_ROOM, null);
    }

    /**
     * Check if logged in user is admin
     * 
     * @return true if user is admin, false otherwise
     */
    public boolean isAdmin() {
        String role = getUserRole();
        return role != null && role.equalsIgnoreCase("Admin");
    }

    /**
     * Check if logged in user is student
     * 
     * @return true if user is student, false otherwise
     */
    public boolean isStudent() {
        String role = getUserRole();
        return role != null && role.equalsIgnoreCase("Student");
    }

    /**
     * Logout user - clear all session data
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
