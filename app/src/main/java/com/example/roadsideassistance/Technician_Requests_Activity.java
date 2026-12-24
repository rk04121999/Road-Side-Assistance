
package com.example.roadsideassistance;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Technician_Requests_Activity extends AppCompatActivity {

    private TextView tvTechnicianName;
    private TextView tvTechnicianEmail;
    private TextView tvTotalJobs;
    private TextView tvActiveJobs;
    private TextView tvCompletedJobs;
    private TextView tvPendingJobs;
    private TextView tvInProgressJobs;
    private TextView tvCompletionRate;
    private TextView tvTechnicianRating;
    private TextView tvTechnicianMessage;

    private Button btnTechnicianLogout;

    private RecyclerView recyclerTechnicianRequests;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String technicianEmail;
    private String technicianUid;
    private String technicianName = "Technician";

    private int totalJobCount = 0;
    private int activeJobCount = 0;
    private int completedJobCount = 0;
    private int pendingJobCount = 0;
    private int inProgressJobCount = 0;
    private int completionRate = 0;

    private double averageTechnicianRating = 0.0;

    private TechnicianRequestAdapter adapter;

    private final List<DocumentSnapshot> requestList = new ArrayList<>();

    private ListenerRegistration requestListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_requests);

        tvTechnicianMessage = findViewById(R.id.tvTechnicianMessage);
        recyclerTechnicianRequests = findViewById(R.id.recyclerTechnicianRequests);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        technicianEmail = user.getEmail().trim().toLowerCase(Locale.ROOT);
        technicianUid = user.getUid();

        recyclerTechnicianRequests.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TechnicianRequestAdapter(requestList, this::showJobActions);
        recyclerTechnicianRequests.setAdapter(adapter);

        loadTechnicianProfile();
        loadAssignedRequests();
        loadTechnicianRating();
    }

    private void loadTechnicianProfile() {
        db.collection("mechanics")
                .whereEqualTo("uid", technicianUid)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (!querySnapshot.isEmpty()) {
                        String name = querySnapshot.getDocuments()
                                .get(0).getString("name");

                        if (name != null && !name.trim().isEmpty()) {
                            technicianName = name.trim();
                        }
                    }

                    updateHeader();
                });
    }

    private void loadAssignedRequests() {
        tvTechnicianMessage.setVisibility(View.VISIBLE);
        tvTechnicianMessage.setText("Loading your assigned jobs...");

        requestListener = db.collection("serviceRequests")
                .whereEqualTo("technicianEmail", technicianEmail)
                .addSnapshotListener((querySnapshot, error) -> {

                    if (error != null) {
                        tvTechnicianMessage.setVisibility(View.VISIBLE);
                        tvTechnicianMessage.setText(
                                "Unable to load jobs. Please try again."
                        );

                        Toast.makeText(
                                this,
                                "Error: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    if (querySnapshot == null) {
                        return;
                    }

                    requestList.clear();
                    requestList.addAll(querySnapshot.getDocuments());

                    updateJobCounts();

                    adapter.notifyDataSetChanged();

                    if (requestList.isEmpty()) {
                        tvTechnicianMessage.setVisibility(View.VISIBLE);
                        tvTechnicianMessage.setText(
                                "No assigned jobs available right now."
                        );
                    } else {
                        tvTechnicianMessage.setVisibility(View.GONE);
                    }
                });
    }

    private void loadTechnicianRating() {

        db.collection("feedback")
                .whereEqualTo("technicianEmail", technicianEmail)
                .get()
                .addOnSuccessListener(snapshot -> {

                    int totalRatings = 0;
                    int ratingSum = 0;

                    for (DocumentSnapshot document : snapshot.getDocuments()) {

                        Long rating = document.getLong("technicianRating");

                        if (rating != null && rating >= 1 && rating <= 5) {
                            ratingSum += rating;
                            totalRatings++;
                        }
                    }

                    if (totalRatings > 0) {
                        averageTechnicianRating =
                                (double) ratingSum / totalRatings;
                    } else {
                        averageTechnicianRating = 0.0;
                    }

                    updateHeader();

                    if (adapter != null && !requestList.isEmpty()) {
                        adapter.notifyItemChanged(0);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Unable to load customer ratings: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void updateJobCounts() {

        int total = requestList.size();
        int active = 0;
        int completed = 0;
        int pending = 0;
        int inProgress = 0;

        for (DocumentSnapshot document : requestList) {

            String status = document.getString("status");

            if (status == null) {
                continue;
            }

            if ("Completed".equalsIgnoreCase(status)) {
                completed++;
            }

            if ("Assigned".equalsIgnoreCase(status)
                    || "Pending".equalsIgnoreCase(status)) {
                pending++;
            }

            if ("Accepted".equalsIgnoreCase(status)
                    || "Assigned".equalsIgnoreCase(status)
                    || "In Progress".equalsIgnoreCase(status)) {
                active++;
            }

            if ("In Progress".equalsIgnoreCase(status)) {
                inProgress++;
            }
        }

        totalJobCount = total;
        activeJobCount = active;
        completedJobCount = completed;
        pendingJobCount = pending;
        inProgressJobCount = inProgress;

        completionRate = total == 0
                ? 0
                : (completed * 100) / total;

        updateHeader();
    }

    private void updateHeader() {

        if (tvTechnicianName != null) {
            tvTechnicianName.setText("Welcome, " + technicianName);
        }

        if (tvTechnicianEmail != null) {
            tvTechnicianEmail.setText(technicianEmail);
        }

        if (tvTotalJobs != null) {
            tvTotalJobs.setText(String.valueOf(totalJobCount));
        }

        if (tvActiveJobs != null) {
            tvActiveJobs.setText(String.valueOf(activeJobCount));
        }

        if (tvCompletedJobs != null) {
            tvCompletedJobs.setText(String.valueOf(completedJobCount));
        }

        if (tvPendingJobs != null) {
            tvPendingJobs.setText(String.valueOf(pendingJobCount));
        }

        if (tvInProgressJobs != null) {
            tvInProgressJobs.setText(String.valueOf(inProgressJobCount));
        }

        if (tvCompletionRate != null) {
            tvCompletionRate.setText(completionRate + "%");
        }

        if (tvTechnicianRating != null) {
            tvTechnicianRating.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.1f/5",
                            averageTechnicianRating
                    )
            );
        }
    }

    private void showJobActions(DocumentSnapshot document) {

        String status = document.getString("status");

        if (status == null) {
            return;
        }

        if (!isAssignedToCurrentTechnician(document)) {
            Toast.makeText(
                    this,
                    "This job is not assigned to you.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if ("Assigned".equalsIgnoreCase(status)) {

            String[] options = {"Accept Job", "Reject Job"};

            new AlertDialog.Builder(this)
                    .setTitle("Manage Service Request")
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {
                            updateJobStatus(document, "Accepted");
                        } else {
                            updateJobStatus(document, "Rejected");
                        }

                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        } else if ("Accepted".equalsIgnoreCase(status)) {

            String journeyStatus = document.getString("journeyStatus");

            if ("ON_THE_WAY".equalsIgnoreCase(journeyStatus)) {

                confirmJourneyAction(
                        document,
                        "Mark Arrived",
                        "Have you reached the customer's location?",
                        "ARRIVED_WAITING_CONFIRMATION"
                );

            } else if ("ARRIVED_WAITING_CONFIRMATION".equalsIgnoreCase(journeyStatus)) {

                Toast.makeText(
                        this,
                        "Waiting for the customer to confirm your arrival.",
                        Toast.LENGTH_LONG
                ).show();

            } else {

                confirmJourneyAction(
                        document,
                        "Start Journey",
                        "Are you ready to travel to the customer's location?",
                        "ON_THE_WAY"
                );
            }

        } else if ("In Progress".equalsIgnoreCase(status)) {

            confirmStatusChange(
                    document,
                    "Complete Job",
                    "Are you sure this service has been completed?",
                    "Completed"
            );
        }
    }

    private boolean isAssignedToCurrentTechnician(DocumentSnapshot document) {

        String assignedEmail = document.getString("technicianEmail");

        return assignedEmail != null
                && assignedEmail.trim().equalsIgnoreCase(technicianEmail);
    }

    private void confirmJourneyAction(
            DocumentSnapshot document,
            String title,
            String message,
            String journeyStatus
    ) {

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(
                        "Confirm",
                        (dialog, which) ->
                                updateJourneyStatus(document, journeyStatus)
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateJourneyStatus(
            DocumentSnapshot document,
            String journeyStatus
    ) {

        if (!isAssignedToCurrentTechnician(document)) {
            Toast.makeText(
                    this,
                    "This job is not assigned to you.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Map<String, Object> updates = new HashMap<>();

        updates.put("journeyStatus", journeyStatus);
        updates.put("updatedAt", FieldValue.serverTimestamp());

        if ("ON_THE_WAY".equals(journeyStatus)) {

            updates.put("journeyStartedAt", FieldValue.serverTimestamp());
            updates.put("journeyStartedBy", technicianUid);
            updates.put("arrivalConfirmed", false);
            updates.put("arrivalConfirmedAt", null);
            updates.put("arrivalConfirmedBy", null);
        }

        if ("ARRIVED_WAITING_CONFIRMATION".equals(journeyStatus)) {

            updates.put("mechanicMarkedArrivedAt", FieldValue.serverTimestamp());
            updates.put("mechanicMarkedArrivedBy", technicianUid);
        }

        db.collection("serviceRequests")
                .document(document.getId())
                .update(updates)
                .addOnSuccessListener(unused -> {

                    String message = "ON_THE_WAY".equals(journeyStatus)
                            ? "Journey started. Customer will be notified."
                            : "Arrival marked. Waiting for customer confirmation.";

                    Toast.makeText(
                            this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Could not update journey: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void confirmStatusChange(
            DocumentSnapshot document,
            String title,
            String message,
            String newStatus
    ) {

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(
                        "Confirm",
                        (dialog, which) ->
                                updateJobStatus(document, newStatus)
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateJobStatus(
            DocumentSnapshot document,
            String newStatus
    ) {

        if (!isAssignedToCurrentTechnician(document)) {
            Toast.makeText(
                    this,
                    "This job is not assigned to you.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Map<String, Object> updates = new HashMap<>();

        updates.put("status", newStatus);
        updates.put("updatedAt", FieldValue.serverTimestamp());

        db.collection("serviceRequests")
                .document(document.getId())
                .update(updates)
                .addOnSuccessListener(unused ->
                        Toast.makeText(
                                this,
                                "Job status updated to " + newStatus,
                                Toast.LENGTH_SHORT
                        ).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Could not update status: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void logoutTechnician() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    if (requestListener != null) {
                        requestListener.remove();
                    }

                    auth.signOut();

                    Intent intent = new Intent(
                            Technician_Requests_Activity.this,
                            MainActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (requestListener != null) {
            requestListener.remove();
        }
    }

    interface JobActionListener {
        void onJobAction(DocumentSnapshot document);
    }

    class TechnicianRequestAdapter
            extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private static final int TYPE_HEADER = 0;
        private static final int TYPE_JOB = 1;

        private final List<DocumentSnapshot> requests;
        private final JobActionListener listener;

        TechnicianRequestAdapter(
                List<DocumentSnapshot> requests,
                JobActionListener listener
        ) {
            this.requests = requests;
            this.listener = listener;
        }

        @Override
        public int getItemViewType(int position) {

            if (position == 0) {
                return TYPE_HEADER;
            }

            return TYPE_JOB;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType
        ) {

            if (viewType == TYPE_HEADER) {

                View view = LayoutInflater.from(parent.getContext())
                        .inflate(
                                R.layout.item_technician_dashboard_header,
                                parent,
                                false
                        );

                return new HeaderViewHolder(view);
            }

            View view = LayoutInflater.from(parent.getContext())
                    .inflate(
                            R.layout.item_technician_request,
                            parent,
                            false
                    );

            return new JobViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                @NonNull RecyclerView.ViewHolder holder,
                int position
        ) {

            if (holder instanceof HeaderViewHolder) {

                HeaderViewHolder header = (HeaderViewHolder) holder;

                header.tvTechnicianName.setText("Welcome, " + technicianName);
                header.tvTechnicianEmail.setText(technicianEmail);

                header.tvTotalJobs.setText(String.valueOf(totalJobCount));
                header.tvActiveJobs.setText(String.valueOf(activeJobCount));
                header.tvCompletedJobs.setText(String.valueOf(completedJobCount));

                header.tvPendingJobs.setText(String.valueOf(pendingJobCount));
                header.tvInProgressJobs.setText(String.valueOf(inProgressJobCount));
                header.tvCompletionRate.setText(completionRate + "%");

                header.tvTechnicianRating.setText(
                        String.format(
                                Locale.getDefault(),
                                "%.1f/5",
                                averageTechnicianRating
                        )
                );

                header.btnTechnicianLogout.setOnClickListener(
                        v -> logoutTechnician()
                );

            } else if (holder instanceof JobViewHolder) {

                JobViewHolder jobHolder = (JobViewHolder) holder;

                DocumentSnapshot document = requests.get(position - 1);

                String service = getValue(
                        document,
                        "serviceType",
                        "Service Request"
                );

                String vehicle = getValue(
                        document,
                        "vehicleType",
                        "Not provided"
                );

                String issue = getValue(
                        document,
                        "issue",
                        "Not provided"
                );

                String location = getValue(
                        document,
                        "location",
                        "Not provided"
                );

                String customer = getValue(
                        document,
                        "userName",
                        getValue(
                                document,
                                "customerName",
                                getValue(
                                        document,
                                        "userEmail",
                                        "Not provided"
                                )
                        )
                );

                String phone = getValue(
                        document,
                        "userPhone",
                        getValue(
                                document,
                                "customerPhone",
                                ""
                        )
                );

                String status = getValue(
                        document,
                        "status",
                        "Unknown"
                );

                String journeyStatus = getValue(
                        document,
                        "journeyStatus",
                        ""
                );

                jobHolder.tvJobService.setText(service);
                jobHolder.tvJobVehicle.setText("Vehicle: " + vehicle);
                jobHolder.tvJobIssue.setText("Issue: " + issue);
                jobHolder.tvJobLocation.setText("Location: " + location);
                jobHolder.tvJobCustomer.setText("Customer: " + customer);

                if (phone.trim().isEmpty()) {

                    jobHolder.tvJobPhone.setVisibility(View.GONE);

                } else {

                    jobHolder.tvJobPhone.setVisibility(View.VISIBLE);
                    jobHolder.tvJobPhone.setText("Phone: " + phone);
                }

                jobHolder.tvJobStatus.setText(status);
                setStatusColor(jobHolder.tvJobStatus, status);

                if ("Assigned".equalsIgnoreCase(status)) {

                    jobHolder.btnJobAction.setText("Review Job");
                    jobHolder.btnJobAction.setEnabled(true);

                } else if ("Accepted".equalsIgnoreCase(status)) {

                    if ("ON_THE_WAY".equalsIgnoreCase(journeyStatus)) {

                        jobHolder.btnJobAction.setText("Mark Arrived");
                        jobHolder.btnJobAction.setEnabled(true);

                    } else if ("ARRIVED_WAITING_CONFIRMATION".equalsIgnoreCase(journeyStatus)) {

                        jobHolder.btnJobAction.setText("Waiting for Customer");
                        jobHolder.btnJobAction.setEnabled(false);

                    } else {

                        jobHolder.btnJobAction.setText("Start Journey");
                        jobHolder.btnJobAction.setEnabled(true);
                    }

                } else if ("In Progress".equalsIgnoreCase(status)) {

                    jobHolder.btnJobAction.setText("Complete Job");
                    jobHolder.btnJobAction.setEnabled(true);

                } else {

                    jobHolder.btnJobAction.setText(status);
                    jobHolder.btnJobAction.setEnabled(false);
                }

                jobHolder.btnJobAction.setOnClickListener(
                        v -> listener.onJobAction(document)
                );
            }
        }

        private String getValue(
                DocumentSnapshot document,
                String key,
                String fallback
        ) {

            String value = document.getString(key);

            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }

            return value.trim();
        }

        private void setStatusColor(
                TextView textView,
                String status
        ) {

            if ("Completed".equalsIgnoreCase(status)) {

                textView.setTextColor(Color.parseColor("#198754"));

            } else if ("Pending".equalsIgnoreCase(status)
                    || "Rejected".equalsIgnoreCase(status)
                    || "Cancelled".equalsIgnoreCase(status)) {

                textView.setTextColor(Color.parseColor("#D32F2F"));

            } else if ("In Progress".equalsIgnoreCase(status)
                    || "Accepted".equalsIgnoreCase(status)) {

                textView.setTextColor(Color.parseColor("#1976D2"));

            } else {

                textView.setTextColor(Color.parseColor("#E6A000"));
            }
        }

        @Override
        public int getItemCount() {
            return requests.size() + 1;
        }

        class HeaderViewHolder extends RecyclerView.ViewHolder {

            TextView tvTechnicianName;
            TextView tvTechnicianEmail;
            TextView tvTotalJobs;
            TextView tvActiveJobs;
            TextView tvCompletedJobs;
            TextView tvPendingJobs;
            TextView tvInProgressJobs;
            TextView tvCompletionRate;
            TextView tvTechnicianRating;

            Button btnTechnicianLogout;

            HeaderViewHolder(@NonNull View itemView) {
                super(itemView);

                tvTechnicianName = itemView.findViewById(R.id.tvTechnicianName);
                tvTechnicianEmail = itemView.findViewById(R.id.tvTechnicianEmail);

                tvTotalJobs = itemView.findViewById(R.id.tvTotalJobs);
                tvActiveJobs = itemView.findViewById(R.id.tvActiveJobs);
                tvCompletedJobs = itemView.findViewById(R.id.tvCompletedJobs);

                tvPendingJobs = itemView.findViewById(R.id.tvPendingJobs);
                tvInProgressJobs = itemView.findViewById(R.id.tvInProgressJobs);
                tvCompletionRate = itemView.findViewById(R.id.tvCompletionRate);
                tvTechnicianRating = itemView.findViewById(R.id.tvTechnicianRating);

                btnTechnicianLogout = itemView.findViewById(R.id.btnTechnicianLogout);

                Technician_Requests_Activity.this.tvTechnicianName = tvTechnicianName;
                Technician_Requests_Activity.this.tvTechnicianEmail = tvTechnicianEmail;

                Technician_Requests_Activity.this.tvTotalJobs = tvTotalJobs;
                Technician_Requests_Activity.this.tvActiveJobs = tvActiveJobs;
                Technician_Requests_Activity.this.tvCompletedJobs = tvCompletedJobs;

                Technician_Requests_Activity.this.tvPendingJobs = tvPendingJobs;
                Technician_Requests_Activity.this.tvInProgressJobs = tvInProgressJobs;
                Technician_Requests_Activity.this.tvCompletionRate = tvCompletionRate;
                Technician_Requests_Activity.this.tvTechnicianRating = tvTechnicianRating;

                Technician_Requests_Activity.this.btnTechnicianLogout = btnTechnicianLogout;
            }
        }

        class JobViewHolder extends RecyclerView.ViewHolder {

            TextView tvJobService;
            TextView tvJobStatus;
            TextView tvJobVehicle;
            TextView tvJobIssue;
            TextView tvJobLocation;
            TextView tvJobCustomer;
            TextView tvJobPhone;

            Button btnJobAction;

            CardView cardJob;

            JobViewHolder(@NonNull View itemView) {
                super(itemView);

                cardJob = itemView.findViewById(R.id.cardTechnicianJob);

                tvJobService = itemView.findViewById(R.id.tvJobService);
                tvJobStatus = itemView.findViewById(R.id.tvJobStatus);
                tvJobVehicle = itemView.findViewById(R.id.tvJobVehicle);
                tvJobIssue = itemView.findViewById(R.id.tvJobIssue);
                tvJobLocation = itemView.findViewById(R.id.tvJobLocation);
                tvJobCustomer = itemView.findViewById(R.id.tvJobCustomer);
                tvJobPhone = itemView.findViewById(R.id.tvJobPhone);

                btnJobAction = itemView.findViewById(R.id.btnJobAction);
            }
        }
    }
}
