package com.example.medilocker;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import com.example.medilocker.ui.BaseActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.ActivityMainBinding;
import com.example.medilocker.ui.AccessRequestsViewModel;
import com.example.medilocker.ui.ViewModelFactory;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends BaseActivity {

    public static final String EXTRA_USER_ROLE = "extra_user_role";
    public static final String EXTRA_START_DESTINATION = "extra_start_destination";

    private ActivityMainBinding binding;
    private AppBarConfiguration appBarConfiguration;
    private NavController navController;
    private String userRole;
    private AccessRequestsViewModel accessRequestsViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRole = getIntent().getStringExtra(EXTRA_USER_ROLE);

        setSupportActionBar(binding.topAppBar);
        
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_activity_main);
        navController = navHostFragment.getNavController();
        
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,
                R.id.nav_patients,
                R.id.nav_prescriptions,
                R.id.nav_access_requests
        ).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        int startDest = getIntent().getIntExtra(EXTRA_START_DESTINATION, -1);
        if (startDest != -1) {
            navController.navigate(startDest);
        } else if ("patient".equals(userRole)) {
            // Patients should never see the HomeFragment (doctor/admin dashboard)
            navController.navigate(R.id.nav_prescriptions);
        }

        binding.topAppBar.setOnMenuItemClickListener(this::handleToolbarActions);

        setupMenuByRole();
        setupNotificationBadge();
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int startDest = intent.getIntExtra(EXTRA_START_DESTINATION, -1);
        if (startDest != -1 && navController != null) {
            navController.navigate(startDest);
        }
    }

    private void setupNotificationBadge() {
        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        accessRequestsViewModel = new ViewModelProvider(this, factory).get(AccessRequestsViewModel.class);

        if ("patient".equals(userRole)) {
            accessRequestsViewModel.getRequests().observe(this, requests -> {
                BadgeDrawable badge = binding.bottomNavigation.getOrCreateBadge(R.id.nav_access_requests);
                if (requests != null && !requests.isEmpty()) {
                    int pendingCount = 0;
                    for (com.example.medilocker.data.remote.api.AccessRequestsApi.AccessRequest r : requests) {
                        if ("pending".equals(r.status)) pendingCount++;
                    }
                    if (pendingCount > 0) {
                        badge.setVisible(true);
                        badge.setNumber(pendingCount);
                    } else {
                        badge.setVisible(false);
                    }
                } else {
                    badge.setVisible(false);
                }
            });
            accessRequestsViewModel.fetchPendingRequests();
        }
    }

    private void setupMenuByRole() {
        Menu menu = binding.bottomNavigation.getMenu();
        // Hide/Show items based on role
        if ("patient".equals(userRole)) {
            menu.findItem(R.id.nav_home).setVisible(false);
            menu.findItem(R.id.nav_patients).setVisible(false);
            menu.findItem(R.id.nav_access_requests).setVisible(true);
            menu.findItem(R.id.nav_prescriptions).setTitle("My Records");
        } else if ("doctor".equals(userRole)) {
            menu.findItem(R.id.nav_patients).setVisible(true);
            menu.findItem(R.id.nav_access_requests).setVisible(true);
            menu.findItem(R.id.nav_prescriptions).setTitle("My Prescriptions");
        } else if ("labassistant".equals(userRole)) {
            menu.findItem(R.id.nav_patients).setVisible(true);
            menu.findItem(R.id.nav_access_requests).setVisible(true);
            menu.findItem(R.id.nav_prescriptions).setTitle("Lab Reports");
        } else if ("admin".equals(userRole)) {
            // Admin sees everything
        }
    }

    private boolean handleToolbarActions(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_notifications) {
            Snackbar.make(binding.bottomNavigation, R.string.coming_soon, Snackbar.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.action_scan_qr) {
            startActivity(new android.content.Intent(this, com.example.medilocker.ui.QRScanActivity.class));
            return true;
        }
        return NavigationUI.onNavDestinationSelected(item, navController);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_top_app_bar, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}