package com.example.roadsideassistance;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeUpcomingBookingAdapter extends RecyclerView.Adapter<HomeUpcomingBookingAdapter.BookingViewHolder> {

    private final Context context;
    private final List<DocumentSnapshot> bookingList;

    private final SimpleDateFormat storedDateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    private final SimpleDateFormat displayDateFormat =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    private final SimpleDateFormat storedTimeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    private final SimpleDateFormat displayTimeFormat =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public HomeUpcomingBookingAdapter(Context context, List<DocumentSnapshot> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_home_upcoming_booking, parent, false);

        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {

        DocumentSnapshot document = bookingList.get(position);

        String serviceType = document.getString("serviceType");
        String vehicleType = document.getString("vehicleType");
        String status = document.getString("status");

        String preferredDate = document.getString("preferredDate");
        String preferredTime = document.getString("preferredTime");

        holder.tvBookingService.setText(
                serviceType == null || serviceType.trim().isEmpty()
                        ? "Service Booking" : serviceType
        );

        holder.tvBookingVehicle.setText(
                vehicleType == null || vehicleType.trim().isEmpty()
                        ? "Vehicle not specified" : vehicleType
        );

        holder.tvBookingStatus.setText(
                status == null || status.trim().isEmpty()
                        ? "Pending" : status
        );

        if (preferredDate != null && !preferredDate.trim().isEmpty()) {
            try {
                Date date = storedDateFormat.parse(preferredDate);
                holder.tvBookingDate.setText(
                        "Date: " + (date != null
                                ? displayDateFormat.format(date)
                                : preferredDate)
                );
            } catch (ParseException e) {
                holder.tvBookingDate.setText("Date: " + preferredDate);
            }
        } else {
            holder.tvBookingDate.setText("Date: Not scheduled");
        }

        if (preferredTime != null && !preferredTime.trim().isEmpty()) {
            try {
                Date time = storedTimeFormat.parse(preferredTime);
                holder.tvBookingTime.setText(
                        "Time: " + (time != null
                                ? displayTimeFormat.format(time)
                                : preferredTime)
                );
            } catch (ParseException e) {
                holder.tvBookingTime.setText("Time: " + preferredTime);
            }
        } else {
            holder.tvBookingTime.setText("Time: Not scheduled");
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, My_Requests_Activity.class);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {

        TextView tvBookingService;
        TextView tvBookingVehicle;
        TextView tvBookingDate;
        TextView tvBookingTime;
        TextView tvBookingStatus;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBookingService = itemView.findViewById(R.id.tvBookingService);
            tvBookingVehicle = itemView.findViewById(R.id.tvBookingVehicle);
            tvBookingDate = itemView.findViewById(R.id.tvBookingDate);
            tvBookingTime = itemView.findViewById(R.id.tvBookingTime);
            tvBookingStatus = itemView.findViewById(R.id.tvBookingStatus);
        }
    }
}
