package com.example.roadsideassistance;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ManageServiceProviderProfileActivity extends AppCompatActivity {

    private EditText etProviderName;
    private EditText etBusinessName;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etAddress;
    private EditText etCity;
    private EditText etServiceArea;
    private EditText etExperience;

    private Button btnSave;

    private FirebaseFirestore db;
    private String providerUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_service_provider_profile);

        etProviderName = findViewById(R.id.etManageProviderName);
        etBusinessName = findViewById(R.id.etManageBusinessName);
        etPhone = findViewById(R.id.etManageProviderPhone);
        etEmail = findViewById(R.id.etManageProviderEmail);
        etAddress = findViewById(R.id.etManageBusinessAddress);
        etCity = findViewById(R.id.etManageProviderCity);
        etServiceArea = findViewById(R.id.etManageServiceArea);
        etExperience = findViewById(R.id.etManageProviderExperience);

        btnSave = findViewById(R.id.btnSaveProviderProfile);

        db = FirebaseFirestore.getInstance();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        providerUid = user.getUid();

        loadProviderProfile();

        btnSave.setOnClickListener(view -> saveProviderProfile());
    }

    private void loadProviderProfile() {

        db.collection("serviceProviders")
                .document(providerUid)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        Toast.makeText(this, "Provider profile not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    etProviderName.setText(document.getString("providerName"));
                    etBusinessName.setText(document.getString("businessName"));
                    etPhone.setText(document.getString("phone"));
                    etEmail.setText(document.getString("email"));
                    etAddress.setText(document.getString("address"));
                    etCity.setText(document.getString("city"));
                    etServiceArea.setText(document.getString("serviceArea"));
                    etExperience.setText(document.getString("experience"));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Unable to load profile: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void saveProviderProfile() {

        String providerName = etProviderName.getText().toString().trim();
        String businessName = etBusinessName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String serviceArea = etServiceArea.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();

        if (providerName.isEmpty() || businessName.isEmpty()
                || phone.isEmpty() || email.isEmpty()
                || address.isEmpty() || city.isEmpty()
                || serviceArea.isEmpty() || experience.isEmpty()) {

            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phone.length() != 10) {
            etPhone.setError("Enter a valid 10 digit phone number");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            return;
        }

        if (!experience.matches("[0-9]+")) {
            etExperience.setError("Enter experience in years");
            return;
        }

        btnSave.setEnabled(false);

        db.collection("serviceProviders")
                .document(providerUid)
                .update(
                        "providerName", providerName,
                        "businessName", businessName,
                        "phone", phone,
                        "email", email,
                        "address", address,
                        "city", city,
                        "serviceArea", serviceArea,
                        "experience", experience,
                        "updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Business profile updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Unable to update profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}

