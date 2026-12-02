
package com.example.roadsideassistance;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Admin_Service_Providers_Activity extends AppCompatActivity {

    private FirebaseFirestore db;
    private LinearLayout layoutProviderApplications;
    private TextView tvProviderApplicationMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_service_providers);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || user.getEmail() == null
                || !user.getEmail().equalsIgnoreCase("admin@rsa.com")) {

            Toast.makeText(this, "Authorized admin account required",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        layoutProviderApplications = findViewById(R.id.layoutProviderApplications);
        tvProviderApplicationMessage = findViewById(R.id.tvProviderApplicationMessage);

        user.getIdToken(true)
                .addOnSuccessListener(token -> loadApplications())
                .addOnFailureListener(e ->
                        showMessage("Unable to verify admin account: " + e.getMessage()));
    }

    private void loadApplications() {

        tvProviderApplicationMessage.setText("Loading applications...");

        db.collection("serviceProviders")
                .whereEqualTo("verificationStatus", "PENDING")
                .get()
                .addOnSuccessListener(snapshot -> {

                    layoutProviderApplications.removeAllViews();

                    if (snapshot.isEmpty()) {
                        tvProviderApplicationMessage.setText(
                                "No pending provider applications found.");
                        return;
                    }

                    tvProviderApplicationMessage.setText(
                            snapshot.size() + " pending applications");

                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        addProviderCard(document);
                    }
                })
                .addOnFailureListener(e -> {
                    tvProviderApplicationMessage.setText(
                            "Unable to load applications.");
                    showMessage(e.getMessage());
                });
    }

    private void addProviderCard(DocumentSnapshot document) {

        View card = LayoutInflater.from(this).inflate(
                R.layout.item_admin_service_provider,
                layoutProviderApplications,
                false
        );

        TextView tvBusiness = card.findViewById(R.id.tvProviderBusiness);
        TextView tvName = card.findViewById(R.id.tvProviderName);
        TextView tvPhone = card.findViewById(R.id.tvProviderPhone);
        TextView tvEmail = card.findViewById(R.id.tvProviderEmail);
        TextView tvAddress = card.findViewById(R.id.tvProviderAddress);
        TextView tvCity = card.findViewById(R.id.tvProviderCity);
        TextView tvArea = card.findViewById(R.id.tvProviderArea);
        TextView tvExperience = card.findViewById(R.id.tvProviderExperience);
        TextView tvServices = card.findViewById(R.id.tvProviderServices);
        TextView tvCharges = card.findViewById(R.id.tvProviderCharges);

        Button btnAccept = card.findViewById(R.id.btnAcceptProvider);
        Button btnReject = card.findViewById(R.id.btnRejectProvider);

        tvBusiness.setText("Business: " + getValue(document, "businessName"));
        tvName.setText("Provider: " + getValue(document, "providerName"));
        tvPhone.setText("Phone: " + getValue(document, "phone"));
        tvEmail.setText("Email: " + getValue(document, "email"));
        tvAddress.setText("Address: " + getValue(document, "address"));
        tvCity.setText("City: " + getValue(document, "city"));
        tvArea.setText("Service Area: " + getValue(document, "serviceArea"));
        tvExperience.setText("Experience: " + getValue(document, "experience"));

        List<String> services = (List<String>) document.get("services");
        Object charges = document.get("serviceCharges");

        tvServices.setText("Services: "
                + (services == null ? "Not provided" : services.toString()));

        tvCharges.setText("Service Charges: "
                + (charges == null ? "Not provided" : charges.toString()));

        layoutProviderApplications.addView(card);

        btnAccept.setOnClickListener(v ->
                updateApplication(document.getId(), "APPROVED", ""));

        btnReject.setOnClickListener(v ->
                showRejectDialog(document.getId()));
    }

    private String getValue(DocumentSnapshot document, String key) {

        String value = document.getString(key);
        return value == null ? "Not provided" : value;
    }

    private void showRejectDialog(String providerId) {

        EditText input = new EditText(this);
        input.setHint("Enter rejection reason");

        new AlertDialog.Builder(this)
                .setTitle("Reject Application")
                .setMessage("Please provide a rejection reason.")
                .setView(input)
                .setPositiveButton("Reject", (dialog, which) -> {

                    String reason = input.getText().toString().trim();

                    if (reason.isEmpty()) {
                        showMessage("Please enter a rejection reason.");
                        return;
                    }

                    updateApplication(providerId, "REJECTED", reason);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateApplication(String providerId, String status, String reason) {

        Map<String, Object> update = new HashMap<>();

        update.put("verificationStatus", status);
        update.put("rejectionReason", reason);
        update.put("updatedAt", FieldValue.serverTimestamp());

        db.collection("serviceProviders")
                .document(providerId)
                .update(update)
                .addOnSuccessListener(result -> {

                    showMessage(status.equals("APPROVED")
                            ? "Provider approved successfully."
                            : "Provider application rejected.");

                    loadApplications();
                })
                .addOnFailureListener(e ->
                        showMessage("Update failed: " + e.getMessage()));
    }

    private void showMessage(String message) {

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
