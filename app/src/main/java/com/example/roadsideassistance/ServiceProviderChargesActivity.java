package com.example.roadsideassistance;

import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ServiceProviderChargesActivity extends AppCompatActivity {

    private LinearLayout layoutServiceCharges;
    private final Map<String, EditText> chargeInputs = new HashMap<>();
    private final Map<String, Object> providerData = new HashMap<>();
    private ArrayList<String> selectedServices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_provider_charges);

        layoutServiceCharges = findViewById(R.id.layoutServiceCharges);
        Button btnSubmit = findViewById(R.id.btnSubmitProviderApplication);

        selectedServices = getIntent().getStringArrayListExtra("services");

        if (selectedServices == null || selectedServices.isEmpty()) {
            Toast.makeText(this, "No services selected. Please register again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        providerData.put("providerUid", getIntent().getStringExtra("providerUid"));
        providerData.put("providerName", getIntent().getStringExtra("providerName"));
        providerData.put("businessName", getIntent().getStringExtra("businessName"));
        providerData.put("phone", getIntent().getStringExtra("phone"));
        providerData.put("email", getIntent().getStringExtra("email"));
        providerData.put("address", getIntent().getStringExtra("address"));
        providerData.put("city", getIntent().getStringExtra("city"));
        providerData.put("serviceArea", getIntent().getStringExtra("serviceArea"));
        providerData.put("experience", getIntent().getStringExtra("experience"));
        providerData.put("services", selectedServices);

        createChargeFields();

        btnSubmit.setOnClickListener(v -> submitApplication());
    }

    private void createChargeFields() {

        for (String service : selectedServices) {

            CardView card = new CardView(this);
            card.setRadius(16);
            card.setCardElevation(4);
            card.setUseCompatPadding(true);

            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(20, 18, 20, 18);
            container.setBackgroundColor(0xFFFFFFFF);

            TextView title = new TextView(this);
            title.setText(service);
            title.setTextSize(17);
            title.setTextColor(0xFFD32F2F);
            title.setTypeface(null, 1);

            TextView description = new TextView(this);
            description.setText("Enter your charge in INR");
            description.setTextSize(13);
            description.setTextColor(0xFF666666);

            EditText chargeInput = new EditText(this);
            chargeInput.setHint("Enter amount (₹)");
            chargeInput.setTextSize(15);
            chargeInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            chargeInput.setSingleLine(true);
            chargeInput.setPadding(12, 10, 12, 10);
            chargeInput.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(0xFFD32F2F)
            );

            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    -1, -2
            );

            LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                    -1, -2
            );
            descriptionParams.topMargin = 6;

            LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                    -1, -2
            );
            inputParams.topMargin = 12;

            container.addView(title, titleParams);
            container.addView(description, descriptionParams);
            container.addView(chargeInput, inputParams);

            card.addView(container);

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    -1, -2
            );
            cardParams.bottomMargin = 12;

            layoutServiceCharges.addView(card, cardParams);
            chargeInputs.put(service, chargeInput);
        }
    }

    private void submitApplication() {

        String uid = FirebaseAuth.getInstance().getCurrentUser() == null
                ? null
                : FirebaseAuth.getInstance().getCurrentUser().getUid();

        if (uid == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> charges = new HashMap<>();

        for (String service : selectedServices) {

            String amountText = chargeInputs.get(service).getText().toString().trim();

            if (amountText.isEmpty()) {
                chargeInputs.get(service).setError("Enter service charge");
                chargeInputs.get(service).requestFocus();
                return;
            }

            double amount;

            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                chargeInputs.get(service).setError("Enter a valid amount");
                return;
            }

            if (amount <= 0 || amount > 1000000) {
                chargeInputs.get(service).setError("Enter an amount between ₹1 and ₹10,00,000");
                return;
            }

            charges.put(service, amount);
        }

        providerData.put("serviceCharges", charges);
        providerData.put("verificationStatus", "PENDING");
        providerData.put("rejectionReason", "");
        providerData.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        providerData.put("updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        Button submitButton = findViewById(R.id.btnSubmitProviderApplication);
        submitButton.setEnabled(false);
        submitButton.setText("Submitting...");

        FirebaseFirestore.getInstance()
                .collection("serviceProviders")
                .document(uid)
                .set(providerData)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(
                            this,
                            "Application submitted successfully. Waiting for admin approval.",
                            Toast.LENGTH_LONG
                    ).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    submitButton.setEnabled(true);
                    submitButton.setText("Submit Application");
                    Toast.makeText(
                            this,
                            "Submission failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
