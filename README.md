# Smart Hostel Complaint Management System 🏨

A comprehensive Android application built with **Java** for managing hostel-related complaints efficiently. This project is designed for university students and administrators to streamline the process of reporting, tracking, and resolving hostel issues.

## 🌟 Key Features

### 👨‍🎓 For Students
*   **Easy Registration & Login**: Secure account creation with room and phone details.
*   **Submit Complaints**: Report issues like Electricity, Water, Internet, or Cleanliness.
*   **Image Evidence**: Multi-media support to attach photos with complaints.
*   **Live Tracking**: Real-time status updates (Pending, In Progress, Resolved).
*   **Personal Dashboard**: View all your submitted complaints and their current status.

### 👨‍💼 For Administrators
*   **Centralized Dashboard**: Oversight of all student complaints across the hostel.
*   **Filter & Sort**: Quickly find complaints by category or current status.
*   **Status Management**: Update complaints from 'Pending' to 'Resolved' with a click.
*   **Statistics**: View total, pending, and resolved counts at a glance.
*   **Delete Control**: Capability to remove invalid or duplicate entries.

### 🎨 App Experience
*   **Material 3 Design**: Modern, clean, and intuitive user interface.
*   **Dark Mode Support**: Full support for system-wide light and dark themes.
*   **Offline First**: Uses local SQLite database for speed and reliability.

## 🛠️ Technology Stack
*   **Language**: Java
*   **Database**: SQLite (Local Data Persistence)
*   **UI Framework**: Material Design 3
*   **Components**: RecyclerView, CoordinatorLayout, ConstraintLayout, Material CardView
*   **Utilities**: SharedPreferences (Session & Theme management)

## 📋 Installation & Setup

1.  **Clone/Download** the project zip file.
2.  Open **Android Studio**.
3.  Go to `File -> Open` and select the `HostelMannagementSystem` folder.
4.  Wait for **Gradle Sync** to complete.
5.  Run the app on an **Emulator** or a physical device.

## 🔑 Default Credentials

For quick testing, you can use the following accounts:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@hostel.com` | `admin123` |
| **Student** | `student@hostel.com` | `student123` |

## 📁 Project Structure

```text
app/src/main/java/com/example/hostelmannagementsystem/
├── activities/       # UI Controllers (Login, Dashboards, Submission)
├── adapters/         # RecyclerView Adapter for Complaints
├── database/         # SQLite Helper and CRUD logic
├── models/           # Data objects (User, Complaint)
├── utils/            # Session, Theme, and Helper classes
└── AppController.java # Global initialization
```

## 📜 License
This project is developed for academic purposes. Feel free to use and modify it for learning.
