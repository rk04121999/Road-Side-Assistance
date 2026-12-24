
package com.example.roadsideassistance;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyRequestAdapter extends RecyclerView.Adapter<MyRequestAdapter.RequestViewHolder> {

    private final Context context;
    private final List<DocumentSnapshot> requestList;
    private final FirebaseFirestore firestore;

    private final SimpleDateFormat storedDateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    private final SimpleDateFormat displayDateFormat =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    private final SimpleDateFormat storedTimeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    private final SimpleDateFormat displayTimeFormat =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public MyRequestAdapter(Context context, List<DocumentSnapshot> requestList) {
        this.context = context;
        this.requestList = requestList;
        this.firestore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_my_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        DocumentSnapshot document = requestList.get(position);

        String requestId = document.getId();
        String serviceType = getText(document, "serviceType", "Service not specified");
        String vehicleType = getText(document, "vehicleType", "Not specified");
        String issue = getText(document, "issue", "Not specified");
        String location = getText(document, "location", "Not specified");
        String status = getText(document, "status", "Pending");
        String fuelType = document.getString("fuelType");
        String fuelQuantity = document.getString("fuelQuantity");
        String bookingNotes = document.getString("bookingNotes");

        if (bookingNotes != null && !bookingNotes.trim().isEmpty()) {
            holder.tvBookingNotes.setText("Booking Notes: " + bookingNotes.trim());
            holder.tvBookingNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvBookingNotes.setText("");
            holder.tvBookingNotes.setVisibility(View.GONE);
        }

        Object priceValue = document.get("estimatedPrice");

        if (priceValue instanceof Number) {
            double price = ((Number) priceValue).doubleValue();

            if (price == Math.floor(price)) {
                holder.tvEstimatedPrice.setText(
                        String.format(Locale.getDefault(), "Estimated Price: ₹%.0f", price)
                );
            } else {
                holder.tvEstimatedPrice.setText(
                        String.format(Locale.getDefault(), "Estimated Price: ₹%.2f", price)
                );
            }
        } else {
            holder.tvEstimatedPrice.setText("Estimated Price: Not available");
        }

        if ("Fuel Delivery".equalsIgnoreCase(serviceType)
                && fuelType != null && !fuelType.trim().isEmpty()
                && fuelQuantity != null && !fuelQuantity.trim().isEmpty()) {

            holder.tvFuelType.setText("Fuel Type: " + fuelType);
            holder.tvFuelQuantity.setText("Quantity: " + fuelQuantity);
            holder.tvFuelType.setVisibility(View.VISIBLE);
            holder.tvFuelQuantity.setVisibility(View.VISIBLE);

        } else {
            holder.tvFuelType.setVisibility(View.GONE);
            holder.tvFuelQuantity.setVisibility(View.GONE);
        }

        holder.requestService.setText(serviceType);
        holder.requestVehicle.setText("Vehicle: " + vehicleType);
        holder.requestIssue.setText("Issue: " + issue);
        holder.requestLocation.setText("Location: " + location);
        holder.requestStatus.setText(status);
        applyStatusStyle(holder.requestStatus, status);

        String preferredDate = document.getString("preferredDate");
        String preferredTime = document.getString("preferredTime");

        if (preferredDate != null && !preferredDate.trim().isEmpty()
                && preferredTime != null && !preferredTime.trim().isEmpty()) {

            try {
                Date date = storedDateFormat.parse(preferredDate);
                Date time = storedTimeFormat.parse(preferredTime);

                if (date != null && time != null) {
                    holder.tvPreferredSchedule.setText(
                            "Preferred Booking: "
                                    + displayDateFormat.format(date)
                                    + " at "
                                    + displayTimeFormat.format(time)
                    );
                    holder.tvPreferredSchedule.setVisibility(View.VISIBLE);
                } else {
                    holder.tvPreferredSchedule.setVisibility(View.GONE);
                }
            } catch (ParseException e) {
                holder.tvPreferredSchedule.setVisibility(View.GONE);
            }

        } else {
            holder.tvPreferredSchedule.setVisibility(View.GONE);
        }

        Object createdAt = document.get("createdAt");

        if (createdAt instanceof Timestamp) {
            Date date = ((Timestamp) createdAt).toDate();
            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            holder.requestDate.setText("Submitted: " + dateFormat.format(date));
        } else {
            holder.requestDate.setText("Submitted: Date unavailable");
        }

        String technicianName = document.getString("technicianName");
        String technicianPhone = document.getString("technicianPhone");
        String technicianVehicle = document.getString("technicianVehicle");

        boolean technicianAssigned =
                technicianName != null && !technicianName.trim().isEmpty()
                        && technicianPhone != null && !technicianPhone.trim().isEmpty()
                        && technicianVehicle != null && !technicianVehicle.trim().isEmpty()
                        && !status.equalsIgnoreCase("Pending")
                        && !status.equalsIgnoreCase("Cancelled");

        if (technicianAssigned) {
            holder.layoutTechnician.setVisibility(View.VISIBLE);
            holder.technicianName.setText("Name: " + technicianName);
            holder.technicianPhone.setText("Phone: " + technicianPhone);
            holder.technicianVehicle.setText("Vehicle: " + technicianVehicle);
            holder.btnCallTechnician.setVisibility(View.VISIBLE);
        } else {
            holder.layoutTechnician.setVisibility(View.GONE);
            holder.technicianName.setText("");
            holder.technicianPhone.setText("");
            holder.technicianVehicle.setText("");
            holder.btnCallTechnician.setVisibility(View.GONE);
        }

        holder.btnCallTechnician.setOnClickListener(v -> {
            if (technicianPhone != null && !technicianPhone.trim().isEmpty()) {
                Intent callIntent = new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:" + Uri.encode(technicianPhone.trim()))
                );
                context.startActivity(callIntent);
            } else {
                Toast.makeText(context, "Technician phone number unavailable",
                        Toast.LENGTH_SHORT).show();
            }
        });

        String journeyStatus = document.getString("journeyStatus");
        Boolean arrivalConfirmedValue = document.getBoolean("arrivalConfirmed");
        boolean arrivalConfirmed = arrivalConfirmedValue != null && arrivalConfirmedValue;

        holder.layoutJourneyStatus.setVisibility(View.GONE);
        holder.btnConfirmMechanicArrived.setVisibility(View.GONE);
        holder.tvJourneyStatus.setText("");

        if (technicianAssigned && journeyStatus != null && !journeyStatus.trim().isEmpty()) {

            holder.layoutJourneyStatus.setVisibility(View.VISIBLE);

            if ("ON_THE_WAY".equals(journeyStatus)) {
                holder.tvJourneyStatus.setText("Mechanic is on the way to your location.");

            } else if ("ARRIVED_WAITING_CONFIRMATION".equals(journeyStatus)
                    && !arrivalConfirmed) {

                holder.tvJourneyStatus.setText(
                        "Mechanic has arrived. Please confirm the arrival."
                );

                holder.btnConfirmMechanicArrived.setVisibility(View.VISIBLE);

            } else if ("ARRIVAL_CONFIRMED".equals(journeyStatus) || arrivalConfirmed) {

                holder.tvJourneyStatus.setText(
                        "Arrival confirmed. Service is in progress."
                );
            }
        }

        holder.btnConfirmMechanicArrived.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Confirm Mechanic Arrival")
                    .setMessage("Has the mechanic reached your location?")
                    .setNegativeButton("Not Yet", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Yes, Confirm", (dialog, which) ->
                            confirmMechanicArrival(document, requestId))
                    .show();
        });

        boolean isPending = status.equalsIgnoreCase("Pending");

        holder.btnEditRequest.setVisibility(isPending ? View.VISIBLE : View.GONE);
        holder.btnCancelRequest.setVisibility(isPending ? View.VISIBLE : View.GONE);
        holder.btnRequestAgain.setVisibility(View.VISIBLE);

        boolean isCompleted = status.equalsIgnoreCase("Completed");
        holder.btnGiveFeedback.setVisibility(isCompleted ? View.VISIBLE : View.GONE);
        holder.btnGiveFeedback.setText("Give Feedback");
        holder.btnGiveFeedback.setEnabled(false);

        if (isCompleted) {
            firestore.collection("feedback")
                    .document(requestId)
                    .get()
                    .addOnSuccessListener(feedbackDocument -> {
                        int currentPosition = holder.getBindingAdapterPosition();

                        if (currentPosition == RecyclerView.NO_POSITION
                                || !requestList.get(currentPosition).getId().equals(requestId)) {
                            return;
                        }

                        if (feedbackDocument.exists()) {
                            holder.btnGiveFeedback.setText("Feedback Submitted");
                            holder.btnGiveFeedback.setEnabled(false);
                        } else {
                            holder.btnGiveFeedback.setText("Give Feedback");
                            holder.btnGiveFeedback.setEnabled(true);
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (holder.getBindingAdapterPosition() != RecyclerView.NO_POSITION) {
                            holder.btnGiveFeedback.setText("Retry Feedback");
                            holder.btnGiveFeedback.setEnabled(true);
                        }
                    });
        }

        holder.btnGiveFeedback.setOnClickListener(v -> {
            Intent intent = new Intent(context, Feedback_Activity.class);
            intent.putExtra("requestId", requestId);
            context.startActivity(intent);
        });

        holder.btnEditRequest.setOnClickListener(v -> {
            Intent intent = new Intent(context, Service_Req_Activity.class);
            intent.putExtra("requestId", requestId);
            intent.putExtra("serviceName", serviceType);
            intent.putExtra("vehicleType", vehicleType);
            intent.putExtra("issue", issue);
            intent.putExtra("location", location);
            context.startActivity(intent);
        });

        holder.btnRequestAgain.setOnClickListener(v -> {
            Intent intent = new Intent(context, Service_Req_Activity.class);
            intent.putExtra("requestAgain", true);
            intent.putExtra("serviceName", serviceType);
            intent.putExtra("againVehicleType", vehicleType);
            intent.putExtra("againIssue", issue);
            intent.putExtra("againLocation", location);
            intent.putExtra("againFuelType", fuelType == null ? "" : fuelType);
            intent.putExtra("againFuelQuantity", fuelQuantity == null ? "" : fuelQuantity);
            context.startActivity(intent);
        });

        holder.btnCancelRequest.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Cancel Service Request")
                    .setMessage("Are you sure you want to cancel this request?")
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Yes, Cancel", (dialog, which) ->
                            firestore.collection("serviceRequests")
                                    .document(requestId)
                                    .update(
                                            "status", "Cancelled",
                                            "updatedAt", FieldValue.serverTimestamp()
                                    )
                                    .addOnSuccessListener(unused ->
                                            Toast.makeText(context,
                                                    "Request cancelled successfully",
                                                    Toast.LENGTH_SHORT).show())
                                    .addOnFailureListener(e ->
                                            Toast.makeText(context,
                                                    "Unable to cancel request: " + e.getMessage(),
                                                    Toast.LENGTH_LONG).show()))
                    .show();
        });
    }

    private void confirmMechanicArrival(DocumentSnapshot document, String requestId) {

        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(context, "Please login again", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserId = auth.getCurrentUser().getUid();
        String requestUserId = document.getString("userId");
        String journeyStatus = document.getString("journeyStatus");
        Boolean arrivalConfirmed = document.getBoolean("arrivalConfirmed");

        if (requestUserId == null || !requestUserId.equals(currentUserId)) {
            Toast.makeText(context, "You cannot confirm this request",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!"ARRIVED_WAITING_CONFIRMATION".equals(journeyStatus)
                || Boolean.TRUE.equals(arrivalConfirmed)) {
            Toast.makeText(context, "Mechanic arrival is not waiting for confirmation",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("serviceRequests")
                .document(requestId)
                .update(
                        "arrivalConfirmed", true,
                        "arrivalConfirmedAt", FieldValue.serverTimestamp(),
                        "arrivalConfirmedBy", currentUserId,
                        "journeyStatus", "ARRIVAL_CONFIRMED",
                        "status", "In Progress",
                        "updatedAt", FieldValue.serverTimestamp()
                )
                .addOnSuccessListener(unused ->
                        Toast.makeText(context,
                                "Mechanic arrival confirmed successfully",
                                Toast.LENGTH_LONG).show())
                .addOnFailureListener(e ->
                        Toast.makeText(context,
                                "Unable to confirm arrival: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private String getText(DocumentSnapshot document, String field, String fallback) {
        String value = document.getString(field);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private void applyStatusStyle(TextView textView, String status) {
        textView.setText(status);
        textView.setTextColor(android.graphics.Color.WHITE);

        int background;

        switch (status.toLowerCase(Locale.ROOT)) {
            case "assigned":
            case "accepted":
                background = android.graphics.Color.rgb(25, 135, 84);
                break;
            case "in progress":
                background = android.graphics.Color.rgb(230, 126, 34);
                break;
            case "completed":
                background = android.graphics.Color.rgb(46, 125, 50);
                break;
            case "cancelled":
            case "rejected":
                background = android.graphics.Color.rgb(198, 40, 40);
                break;
            default:
                background = android.graphics.Color.rgb(198, 40, 40);
                break;
        }

        textView.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(background));
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {

        TextView requestService;
        TextView requestVehicle;
        TextView requestIssue;
        TextView requestLocation;
        TextView requestStatus;
        TextView requestDate;
        TextView tvPreferredSchedule;
        TextView tvEstimatedPrice;
        TextView tvBookingNotes;
        TextView technicianName;
        TextView technicianPhone;
        TextView technicianVehicle;
        TextView tvFuelType;
        TextView tvFuelQuantity;
        TextView tvJourneyStatus;

        LinearLayout layoutTechnician;
        LinearLayout layoutJourneyStatus;

        Button btnEditRequest;
        Button btnCancelRequest;
        Button btnGiveFeedback;
        Button btnRequestAgain;
        Button btnCallTechnician;
        Button btnConfirmMechanicArrived;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            requestService = itemView.findViewById(R.id.RequestService);
            requestVehicle = itemView.findViewById(R.id.RequestVehicle);
            requestIssue = itemView.findViewById(R.id.RequestIssue);
            requestLocation = itemView.findViewById(R.id.RequestLocation);
            requestStatus = itemView.findViewById(R.id.RequestStatus);
            requestDate = itemView.findViewById(R.id.RequestDate);
            tvPreferredSchedule = itemView.findViewById(R.id.tvPreferredSchedule);
            tvFuelType = itemView.findViewById(R.id.tvFuelType);
            tvFuelQuantity = itemView.findViewById(R.id.tvFuelQuantity);
            tvEstimatedPrice = itemView.findViewById(R.id.tvEstimatedPrice);
            tvBookingNotes = itemView.findViewById(R.id.tvBookingNotes);

            layoutTechnician = itemView.findViewById(R.id.layoutTechnician);
            technicianName = itemView.findViewById(R.id.tvTechnicianName);
            technicianPhone = itemView.findViewById(R.id.tvTechnicianPhone);
            technicianVehicle = itemView.findViewById(R.id.tvTechnicianVehicle);

            layoutJourneyStatus = itemView.findViewById(R.id.layoutJourneyStatus);
            tvJourneyStatus = itemView.findViewById(R.id.tvJourneyStatus);
            btnConfirmMechanicArrived =
                    itemView.findViewById(R.id.btnConfirmMechanicArrived);

            btnEditRequest = itemView.findViewById(R.id.btnEditRequest);
            btnCancelRequest = itemView.findViewById(R.id.btnCancelRequest);
            btnGiveFeedback = itemView.findViewById(R.id.btnGiveFeedback);
            btnRequestAgain = itemView.findViewById(R.id.btnRequestAgain);
            btnCallTechnician = itemView.findViewById(R.id.btnCallTechnician);
        }
    }
}
