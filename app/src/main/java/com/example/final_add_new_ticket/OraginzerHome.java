package com.example.final_add_new_ticket;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;


public class OraginzerHome extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.organizer_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setBackgroundColor(getResources().getColor(R.color.color_primary));

        if(getSupportActionBar() != null) {
            toolbar.setTitleTextColor(getResources().getColor(R.color.color_background));
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                String title = "";

                int id = item.getItemId();
                if (id == R.id.nav_manage) {
                    selectedFragment = new ManageEventFragment();
                    title = "Manage Events";
                } else if (id == R.id.nav_add) {
                    selectedFragment = new AddEventFragment();
                    title = "Add New Event";
                } else if (id == R.id.nav_stats) {
                    selectedFragment = new StatsFragment();
                    title = "Dashboard Statistics";
                } else if (id == R.id.nav_user) {
                    selectedFragment = new UserManagementFragment();
                    title = "Colloborator";
                }
                if (selectedFragment != null) {
                    loadFragment(selectedFragment);
                    if(getSupportActionBar() != null) getSupportActionBar().setTitle(title);
                    return true;
                }
                return false;
            }
        });
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_add);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}