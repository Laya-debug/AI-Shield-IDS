package com.aishield.ids.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.aishield.ids.R;
import com.aishield.ids.fragments.AlertCenterFragment;
import com.aishield.ids.fragments.AIPredictionFragment;
import com.aishield.ids.fragments.AnalyticsFragment;
import com.aishield.ids.fragments.AttackHistoryFragment;
import com.aishield.ids.fragments.DashboardFragment;
import com.aishield.ids.fragments.LiveMonitoringFragment;
import com.aishield.ids.fragments.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private TextView tvScreenTitle;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        ImageButton btnQuickAlerts = findViewById(R.id.btnQuickAlerts);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_dashboard) {
                loadFragment(new DashboardFragment(), "SYSTEM DASHBOARD");
                return true;
            } else if (itemId == R.id.navigation_monitoring) {
                loadFragment(new LiveMonitoringFragment(), "LIVE TRAFFIC MONITOR");
                return true;
            } else if (itemId == R.id.navigation_prediction) {
                loadFragment(new AIPredictionFragment(), "AI THREAT DETECTION");
                return true;
            } else if (itemId == R.id.navigation_history) {
                loadFragment(new AttackHistoryFragment(), "ATTACK LOG HISTORY");
                return true;
            } else if (itemId == R.id.navigation_alerts) {
                loadFragment(new AlertCenterFragment(), "ALERT CENTER");
                return true;
            } else if (itemId == R.id.navigation_analytics) {
                loadFragment(new AnalyticsFragment(), "REPORTS & ANALYTICS");
                return true;
            } else if (itemId == R.id.navigation_profile) {
                loadFragment(new ProfileFragment(), "ADMINISTRATOR PROFILE");
                return true;
            }
            return false;
        });

        btnQuickAlerts.setOnClickListener(v -> {
            bottomNavigationView.setSelectedItemId(R.id.navigation_alerts);
        });

        // Handle intent extras from Push Notifications
        handleNotificationIntent(getIntent());

        // Default screen
        if (savedInstanceState == null && getIntent().getStringExtra("OPEN_FRAGMENT") == null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_dashboard);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleNotificationIntent(intent);
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent != null && "ALERTS".equals(intent.getStringExtra("OPEN_FRAGMENT"))) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_alerts);
        }
    }

    public void loadFragment(Fragment fragment, String title) {
        tvScreenTitle.setText(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
