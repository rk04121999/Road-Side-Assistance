
package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Splash_Activity extends AppCompatActivity {

    private static final String ADMIN_EMAIL = "admin@rsa.com";
    private static final String LEGACY_TECHNICIAN_EMAIL = "technician@gmail.com";

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splashLogo);
        TextView title = findViewById(R.id.splashTitle);
        TextView tagline = findViewById(R.id.splashTagline);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        Animation zoom = AnimationUtils.loadAnimation(this, R.anim.splash_zoom);
        Animation fade = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);

        logo.startAnimation(zoom);
        title.startAnimation(fade);
        tagline.startAnimation(fade);

        logo.postDelayed(this::checkLoginSession, 2500);
    }

    private void checkLoginSession() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            openActivity(GetStartedActivity.class);
            return;
        }

        String userEmail = user.getEmail();

        if (userEmail != null && userEmail.equalsIgnoreCase(ADMIN_EMAIL)) {
            openActivity(Admin_Requests_Activity.class);
            return;
        }

        if (userEmail != null && userEmail.equalsIgnoreCase(LEGACY_TECHNICIAN_EMAIL)) {
            openActivity(Technician_Requests_Activity.class);
            return;
        }

        checkMechanicAccount(user);
    }

    private void checkMechanicAccount(FirebaseUser user) {
        db.collection("mechanics")
                .whereEqualTo("uid", user.getUid())
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (!snapshot.isEmpty()) {
                        openActivity(Technician_Requests_Activity.class);
                    } else {
                        checkCustomerAccount(user);
                    }
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(this,
                            "Unable to verify account. Please check your internet connection.",
                            Toast.LENGTH_LONG).show();

                    openActivity(MainActivity.class);
                });
    }

    private void checkCustomerAccount(FirebaseUser user) {
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (document.exists()) {
                        openActivity(HomeActivity.class);
                    } else {
                        openActivity(GetStartedActivity.class);
                    }
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(this,
                            "Unable to load your account. Please try again.",
                            Toast.LENGTH_LONG).show();

                    openActivity(MainActivity.class);
                });
    }

    private void openActivity(Class<?> activityClass) {
        Intent intent = new Intent(Splash_Activity.this, activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
