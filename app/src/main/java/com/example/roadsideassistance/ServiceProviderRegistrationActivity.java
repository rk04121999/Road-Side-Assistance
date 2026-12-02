package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class ServiceProviderRegistrationActivity extends AppCompatActivity {

    private EditText etProviderName, etBusinessName, etProviderPhone;
    private EditText etProviderEmail, etBusinessAddress, etProviderCity;
    private EditText etServiceArea, etProviderExperience;

    private CheckBox cbTowTruck, cbFlatTire, cbBattery;
    private CheckBox cbRoadsideRepair, cbFuelDelivery, cbLockout;
    private CheckBox cbOilDelivery, cbGeneralAssistance;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_provider_registration);

        auth = FirebaseAuth.getInstance();

        etProviderName = findViewById(R.id.etProviderName);
        etBusinessName = findViewById(R.id.etBusinessName);
        etProviderPhone = findViewById(R.id.etProviderPhone);
        etProviderEmail = findViewById(R.id.etProviderEmail);
        etBusinessAddress = findViewById(R.id.etBusinessAddress);
        etProviderCity = findViewById(R.id.etProviderCity);
        etServiceArea = findViewById(R.id.etServiceArea);
        etProviderExperience = findViewById(R.id.etProviderExperience);

        cbTowTruck = findViewById(R.id.cbTowTruck);
        cbFlatTire = findViewById(R.id.cbFlatTire);
        cbBattery = findViewById(R.id.cbBattery);
        cbRoadsideRepair = findViewById(R.id.cbRoadsideRepair);
        cbFuelDelivery = findViewById(R.id.cbFuelDelivery);
        cbLockout = findViewById(R.id.cbLockout);
        cbOilDelivery = findViewById(R.id.cbOilDelivery);
        cbGeneralAssistance = findViewById(R.id.cbGeneralAssistance);

        Button btnSubmit = findViewById(R.id.btnSubmitProviderRegistration);

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (user.getEmail() != null) {
            etProviderEmail.setText(user.getEmail());
        }

        btnSubmit.setOnClickListener(v -> continueToCharges());
    }

    private void continueToCharges() {

        String providerName = etProviderName.getText().toString().trim();
        String businessName = etBusinessName.getText().toString().trim();
        String phone = etProviderPhone.getText().toString().trim();
        String email = etProviderEmail.getText().toString().trim();
        String address = etBusinessAddress.getText().toString().trim();
        String city = etProviderCity.getText().toString().trim();
        String serviceArea = etServiceArea.getText().toString().trim();
        String experience = etProviderExperience.getText().toString().trim();

        if (TextUtils.isEmpty(providerName)) {
            etProviderName.setError("Enter provider name");
            etProviderName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(businessName)) {
            etBusinessName.setError("Enter business name");
            etBusinessName.requestFocus();
            return;
        }

        if (!phone.matches("[0-9]{10}")) {
            etProviderPhone.setError("Enter a valid 10-digit phone number");
            etProviderPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etProviderEmail.setError("Enter a valid email address");
            etProviderEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(address)) {
            etBusinessAddress.setError("Enter business address");
            etBusinessAddress.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(city)) {
            etProviderCity.setError("Enter city");
            etProviderCity.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(serviceArea)) {
            etServiceArea.setError("Enter service area");
            etServiceArea.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(experience)) {
            etProviderExperience.setError("Enter experience");
            etProviderExperience.requestFocus();
            return;
        }

        ArrayList<String> selectedServices = new ArrayList<>();

        if (cbTowTruck.isChecked()) selectedServices.add("Tow Truck");
        if (cbFlatTire.isChecked()) selectedServices.add("Flat Tire Change");
        if (cbBattery.isChecked()) selectedServices.add("Battery Jumpstart");
        if (cbRoadsideRepair.isChecked()) selectedServices.add("Roadside Repair");
        if (cbFuelDelivery.isChecked()) selectedServices.add("Fuel Delivery");
        if (cbLockout.isChecked()) selectedServices.add("Lockout Service");
        if (cbOilDelivery.isChecked()) selectedServices.add("Oil Delivery");
        if (cbGeneralAssistance.isChecked()) selectedServices.add("General Assistance");

        if (selectedServices.isEmpty()) {
            Toast.makeText(this, "Select at least one service", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(
                ServiceProviderRegistrationActivity.this,
                ServiceProviderChargesActivity.class
        );

        intent.putExtra("providerUid", user.getUid());
        intent.putExtra("providerName", providerName);
        intent.putExtra("businessName", businessName);
        intent.putExtra("phone", phone);
        intent.putExtra("email", email);
        intent.putExtra("address", address);
        intent.putExtra("city", city);
        intent.putExtra("serviceArea", serviceArea);
        intent.putExtra("experience", experience);
        intent.putStringArrayListExtra("services", selectedServices);

        startActivity(intent);
    }
}
