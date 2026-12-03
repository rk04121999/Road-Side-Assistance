
package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class ServiceProviderDashboardActivity extends AppCompatActivity {

    private TextView tvBusiness;
    private TextView tvStatus;
    private TextView tvServices;
    private TextView tvCharges;

    private Button btnManageProfile;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_provider_dashboard);

        tvBusiness = findViewById(R.id.tvProviderDashboardBusiness);
        tvStatus = findViewById(R.id.tvProviderDashboardStatus);
        tvServices = findViewById(R.id.tvProviderDashboardServices);
        tvCharges = findViewById(R.id.tvProviderDashboardCharges);

        btnManageProfile = findViewById(R.id.btnManageProviderProfile);

        db = FirebaseFirestore.getInstance();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnManageProfile.setOnClickListener(view -> {
            Intent intent = new Intent(
                    ServiceProviderDashboardActivity.this,
                    ManageServiceProviderProfileActivity.class
            );
            startActivity(intent);
        });

        loadProviderDetails(user.getUid());
    }

    private void loadProviderDetails(String uid) {

        db.collection("serviceProviders")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        Toast.makeText(this, "Provider details not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    String status = document.getString("verificationStatus");

                    if (status == null || !status.equalsIgnoreCase("APPROVED")) {
                        Toast.makeText(this, "Your provider account is not approved", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    String businessName = document.getString("businessName");

                    tvBusiness.setText(
                            businessName == null ? "Service Provider" : businessName
                    );

                    tvStatus.setText("APPROVED");

                    List<String> services = (List<String>) document.get("services");

                    if (services == null || services.isEmpty()) {
                        tvServices.setText("No services registered");
                    } else {
                        StringBuilder serviceText = new StringBuilder();

                        for (String service : services) {
                            serviceText.append("• ")
                                    .append(service)
                                    .append("\n");
                        }

                        tvServices.setText(serviceText.toString());
                    }

                    Map<String, Object> charges =
                            (Map<String, Object>) document.get("serviceCharges");

                    if (charges == null || charges.isEmpty()) {
                        tvCharges.setText("No charges available");
                    } else {
                        StringBuilder chargeText = new StringBuilder();

                        for (Map.Entry<String, Object> entry : charges.entrySet()) {
                            chargeText.append(entry.getKey())
                                    .append(" : ₹")
                                    .append(entry.getValue())
                                    .append("\n");
                        }

                        tvCharges.setText(chargeText.toString());
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            this,
                            "Unable to load provider details: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
