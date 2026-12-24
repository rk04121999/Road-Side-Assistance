
package com.example.roadsideassistance;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Vehicle_Service_History_Activity extends AppCompatActivity {

    private TextView tvHistoryCount;
    private TextView tvHistoryMessage;
    private LinearLayout historyListContainer;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final List<DocumentSnapshot> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_service_history);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tvHistoryCount = findViewById(R.id.tvHistoryCount);
        tvHistoryMessage = findViewById(R.id.tvHistoryMessage);
        historyListContainer = findViewById(R.id.historyListContainer);

        findViewById(R.id.tvHistoryBack).setOnClickListener(v -> finish());

        loadServiceHistory();
    }

    private void loadServiceHistory() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            tvHistoryMessage.setText("Please login to view your service history.");
            tvHistoryMessage.setVisibility(View.VISIBLE);
            tvHistoryCount.setText("Service History");
            return;
        }

        tvHistoryMessage.setText("Loading your completed services...");
        tvHistoryMessage.setVisibility(View.VISIBLE);

        db.collection("serviceRequests")
                .whereEqualTo("userId", user.getUid())
                .whereEqualTo("status", "Completed")
                .get()
                .addOnSuccessListener(snapshot -> {

                    historyList.clear();
                    historyList.addAll(snapshot.getDocuments());

                    Collections.sort(historyList, (first, second) -> {

                        Timestamp firstDate = first.getTimestamp("updatedAt");
                        Timestamp secondDate = second.getTimestamp("updatedAt");

                        if (firstDate == null) {
                            firstDate = first.getTimestamp("createdAt");
                        }

                        if (secondDate == null) {
                            secondDate = second.getTimestamp("createdAt");
                        }

                        long firstTime = firstDate == null ? 0 : firstDate.toDate().getTime();
                        long secondTime = secondDate == null ? 0 : secondDate.toDate().getTime();

                        return Long.compare(secondTime, firstTime);
                    });

                    displayServiceHistory();
                })
                .addOnFailureListener(e -> {
                    tvHistoryCount.setText("Service History");
                    tvHistoryMessage.setText("Unable to load service history. Please try again.");
                    tvHistoryMessage.setVisibility(View.VISIBLE);

                    Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void displayServiceHistory() {

        historyListContainer.removeAllViews();

        int total = historyList.size();

        tvHistoryCount.setText("Completed Services: " + total);

        if (total == 0) {
            tvHistoryMessage.setText("No completed services found yet.");
            tvHistoryMessage.setVisibility(View.VISIBLE);
            return;
        }

        tvHistoryMessage.setVisibility(View.GONE);

        for (DocumentSnapshot document : historyList) {
            addHistoryCard(document);
        }
    }

    private void addHistoryCard(DocumentSnapshot document) {

        CardView card = new CardView(this);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        cardParams.bottomMargin = dp(16);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(18));
        card.setCardElevation(dp(3));
        card.setUseCompatPadding(true);
        card.setCardBackgroundColor(getColor(R.color.color_surface));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView serviceTitle = createText(
                getValue(document, "serviceType", "Service"),
                18,
                getColor(R.color.color_text_primary),
                true
        );

        content.addView(serviceTitle);

        TextView status = createText(
                "✓ COMPLETED",
                11,
                Color.rgb(22, 163, 100),
                true
        );

        status.setPadding(0, dp(8), 0, dp(12));
        content.addView(status);

        addDetail(content, "Vehicle Type",
                getValue(document, "vehicleType", "Not available"));

        addDetail(content, "Issue",
                getValue(document, "issue", "Not available"));

        addDetail(content, "Location",
                getValue(document, "location", "Not available"));

        String mechanicName = getValue(document, "technicianName", "");
        String mechanicPhone = getValue(document, "technicianPhone", "");

        if (!mechanicName.isEmpty()) {
            addDetail(content, "Mechanic", mechanicName);
        }

        if (!mechanicPhone.isEmpty()) {
            addDetail(content, "Mechanic Phone", mechanicPhone);
        }

        String price = getValue(document, "estimatedPrice", "");

        if (!price.isEmpty()) {
            addDetail(content, "Estimated Price", "₹" + price);
        }

        Timestamp date = document.getTimestamp("updatedAt");

        if (date == null) {
            date = document.getTimestamp("createdAt");
        }

        if (date != null) {
            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

            addDetail(content, "Service Date", dateFormat.format(date.toDate()));
        }

        String notes = getValue(document, "bookingNotes", "");

        if (!notes.isEmpty()) {
            addDetail(content, "Booking Notes", notes);
        }

        card.addView(content);
        historyListContainer.addView(card);
    }

    private void addDetail(LinearLayout parent, String label, String value) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        TextView title = createText(
                label,
                12,
                getColor(R.color.color_text_secondary),
                true
        );

        TextView detail = createText(
                value,
                14,
                getColor(R.color.color_text_primary),
                false
        );

        detail.setPadding(0, dp(2), 0, 0);

        row.addView(title);
        row.addView(detail);

        parent.addView(row);
    }

    private TextView createText(String value, int size, int color, boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    private String getValue(DocumentSnapshot document, String field, String defaultValue) {

        Object value = document.get(field);

        if (value == null) {
            return defaultValue;
        }

        return String.valueOf(value);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
