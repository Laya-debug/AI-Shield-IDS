package com.aishield.ids.models;

public class UserProfile {
    private String uid;
    private String name;
    private String email;
    private String mobileNumber;
    private String role;
    private boolean notificationsEnabled;
    private boolean darkModeEnabled;
    private long lastLogin;

    public UserProfile() {}

    public UserProfile(String uid, String name, String email, String mobileNumber, String role, boolean notificationsEnabled, boolean darkModeEnabled, long lastLogin) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.role = role;
        this.notificationsEnabled = notificationsEnabled;
        this.darkModeEnabled = darkModeEnabled;
        this.lastLogin = lastLogin;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public boolean isDarkModeEnabled() { return darkModeEnabled; }
    public void setDarkModeEnabled(boolean darkModeEnabled) { this.darkModeEnabled = darkModeEnabled; }

    public long getLastLogin() { return lastLogin; }
    public void setLastLogin(long lastLogin) { this.lastLogin = lastLogin; }
}
