package com.example.cocomath.ui.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.cocomath.R;
import com.example.cocomath.ui.auth.LoginActivity;
import com.example.cocomath.ui.examen.ExamActivity;
import com.example.cocomath.ui.practice.PracticeFragment;
import com.example.cocomath.ui.profile.ProfileFragment;
import com.example.cocomath.utils.FirebaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private FirebaseHelper firebaseHelper;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firebaseHelper = new FirebaseHelper();

        if (firebaseHelper.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_practice) {
                fragment = new PracticeFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }
            if (fragment != null) {
                loadFragment(fragment);
            }
            return true;
        });

        String uid = firebaseHelper.getCurrentUser().getUid();
        firebaseHelper.loadUserFromFirestore(uid).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null
                    && !task.getResult().isDiagnosticoCompletado()) {
                startActivity(new Intent(this, ExamActivity.class));
            }
        });
    }

    public BottomNavigationView getBottomNavigation() {
        return bottomNavigation;
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    public void navigateToLogin() {
        firebaseHelper.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
