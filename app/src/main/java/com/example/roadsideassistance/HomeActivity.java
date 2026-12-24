package com.example.roadsideassistance;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HomeActivity extends AppCompatActivity {

    LinearLayout bottomNavigationView;

    RecyclerView rvGarageServices;
    RecyclerView rvAvailableMechanics;
    RecyclerView rvUpcomingBookings;

    TextView tvHomeMechanicsMessage;
    TextView tvUpcomingBookingsMessage;
    TextView btnViewAllBookings;

    TextView tvProviderCardTitle;
    TextView tvProviderCardMessage;
    TextView tvProviderCardAction;

    View cardRegisterServiceProvider;
    View layoutUpcomingBookings;

    private RecyclerView rvServiceProviders;
    private TextView tvServiceProvidersMessage;

    private HomeServiceProviderAdapter serviceProviderAdapter;

    private final List<Map<String, Object>> serviceProviderList = new ArrayList<>();

    private ListenerRegistration serviceProviderListener;

    private FirebaseFirestore db;
    private ListenerRegistration mechanicListener;
    private ListenerRegistration favoriteListener;
    private ListenerRegistration bookingListener;
    private ListenerRegistration providerListener;

    private MechanicAdapter mechanicAdapter;
    private HomeUpcomingBookingAdapter upcomingBookingAdapter;

    private final List<Mechanic> mechanicList = new ArrayList<>();
    private final Set<String> favoriteIds = new HashSet<>();
    private final List<DocumentSnapshot> upcomingBookingList = new ArrayList<>();

    private String userId;
    private String providerStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        Button btnEmergency = findViewById(R.id.btnEmergency);

        btnEmergency.setOnClickListener(v -> {

            new androidx.appcompat.app.AlertDialog.Builder(HomeActivity.this)
                    .setTitle("Emergency SOS")
                    .setMessage("Do you need immediate roadside assistance?")
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Continue", (dialog, which) -> {

                        Intent intent = new Intent(
                                HomeActivity.this,
                                Service_Req_Activity.class
                        );

                        intent.putExtra("serviceName", "Emergency Assistance");
                        intent.putExtra("emergencyRequest", true);

                        startActivity(intent);
                    })
                    .show();
        });

        rvServiceProviders = findViewById(R.id.rvServiceProviders);
        tvServiceProvidersMessage = findViewById(R.id.tvServiceProvidersMessage);

        rvServiceProviders.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        rvServiceProviders.setNestedScrollingEnabled(false);

        serviceProviderAdapter = new HomeServiceProviderAdapter(serviceProviderList);
        rvServiceProviders.setAdapter(serviceProviderAdapter);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        TextView btnAvailableMechanics = findViewById(R.id.btnAvailableMechanics);

        btnAvailableMechanics.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, Mechanics_Activity.class);
            startActivity(intent);
        });

        cardRegisterServiceProvider = findViewById(R.id.cardRegisterServiceProvider);
        tvProviderCardTitle = findViewById(R.id.tvProviderCardTitle);
        tvProviderCardMessage = findViewById(R.id.tvProviderCardMessage);
        tvProviderCardAction = findViewById(R.id.tvProviderCardAction);

        cardRegisterServiceProvider.setOnClickListener(v -> openProviderPage());

        loadProviderStatus();
        loadApprovedServiceProviders();

        rvGarageServices = findViewById(R.id.rvGarageServices);

        List<GarageServiceAdapter.GarageService> garageList = new ArrayList<>();

        garageList.add(new GarageServiceAdapter.GarageService(
                "Rk Tow Service",
                "Mirzapur, Ahmedabad.",
                "7687877889",
                "Replace with your real towing service address"
        ));

        garageList.add(new GarageServiceAdapter.GarageService(
                "Towing Expert",
                "C.G Road, Ahmedabad.",
                "7687987989",
                "Replace with your real towing service address"
        ));

        rvGarageServices.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        rvGarageServices.setAdapter(new GarageServiceAdapter(this, garageList));

        rvAvailableMechanics = findViewById(R.id.rvAvailableMechanics);
        tvHomeMechanicsMessage = findViewById(R.id.tvHomeMechanicsMessage);

        rvGarageServices.setNestedScrollingEnabled(false);
        rvAvailableMechanics.setNestedScrollingEnabled(false);

        rvAvailableMechanics.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        mechanicAdapter = new MechanicAdapter(
                this,
                mechanicList,
                favoriteIds,
                db,
                userId
        );

        rvAvailableMechanics.setAdapter(mechanicAdapter);

        layoutUpcomingBookings = findViewById(R.id.layoutUpcomingBookings);
        rvUpcomingBookings = findViewById(R.id.rvUpcomingBookings);
        tvUpcomingBookingsMessage = findViewById(R.id.tvUpcomingBookingsMessage);
        btnViewAllBookings = findViewById(R.id.btnViewAllBookings);

        rvUpcomingBookings.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        rvUpcomingBookings.setNestedScrollingEnabled(false);

        upcomingBookingAdapter = new HomeUpcomingBookingAdapter(
                this,
                upcomingBookingList
        );

        rvUpcomingBookings.setAdapter(upcomingBookingAdapter);

        btnViewAllBookings.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, My_Requests_Activity.class));
        });

        loadHomeMechanics();
        loadHomeFavoriteIds();
        loadUpcomingBookings();

        setupCustomBottomNavigation();
    }

    private void setupCustomBottomNavigation() {

        bottomNavigationView = findViewById(R.id.bottomNavigation);

        LinearLayout navHome = findViewById(R.id.nav_home);
        LinearLayout navServices = findViewById(R.id.nav_services);
        LinearLayout navRequests = findViewById(R.id.nav_requests);
        LinearLayout navProfile = findViewById(R.id.nav_profile);

        selectBottomNavigationItem(navHome);

        navHome.setOnClickListener(v -> {
            selectBottomNavigationItem(navHome);
        });

        navServices.setOnClickListener(v -> {
            selectBottomNavigationItem(navServices);
            startActivity(new Intent(HomeActivity.this, ServicesActivity.class));
        });

        navRequests.setOnClickListener(v -> {
            selectBottomNavigationItem(navRequests);
            startActivity(new Intent(HomeActivity.this, My_Requests_Activity.class));
        });

        navProfile.setOnClickListener(v -> {
            selectBottomNavigationItem(navProfile);
            startActivity(new Intent(HomeActivity.this, Profile_Activity.class));
        });
    }

    private void selectBottomNavigationItem(LinearLayout selectedItem) {

        int[] navigationIds = {
                R.id.nav_home,
                R.id.nav_services,
                R.id.nav_requests,
                R.id.nav_profile
        };

        int selectedColor = ContextCompat.getColor(this, R.color.color_primary);
        int normalColor = ContextCompat.getColor(this, R.color.color_text_secondary);
        int selectedBackground = ContextCompat.getColor(this, R.color.color_primary_light);

        for (int id : navigationIds) {

            LinearLayout item = findViewById(id);

            if (item == null || item.getChildCount() < 2) {
                continue;
            }

            boolean isSelected = item == selectedItem;

            ImageView icon = (ImageView) item.getChildAt(0);
            TextView label = (TextView) item.getChildAt(1);

            int color = isSelected ? selectedColor : normalColor;

            icon.setColorFilter(color);
            label.setTextColor(color);
            label.setTypeface(null, isSelected ? android.graphics.Typeface.BOLD
                    : android.graphics.Typeface.NORMAL);

            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.RECTANGLE);
            background.setCornerRadius(getResources().getDimension(R.dimen.card_radius));
            background.setColor(isSelected ? selectedBackground
                    : android.graphics.Color.TRANSPARENT);

            item.setBackground(background);
        }
    }

    private void loadProviderStatus() {

        if (userId == null) {
            return;
        }

        providerListener = db.collection("serviceProviders")
                .document(userId)
                .addSnapshotListener((document, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        tvProviderCardTitle.setText("Service Provider");
                        tvProviderCardMessage.setText("Unable to check application status.");
                        tvProviderCardAction.setText("Retry");
                        return;
                    }

                    if (document == null || !document.exists()) {
                        providerStatus = "";
                        tvProviderCardTitle.setText("Become a Service Provider");
                        tvProviderCardMessage.setText(
                                "Register your business and offer roadside services"
                        );
                        tvProviderCardAction.setText("Register →");
                        return;
                    }

                    String status = document.getString("verificationStatus");

                    providerStatus = status == null ? "" : status;

                    if (providerStatus.equalsIgnoreCase("PENDING")) {

                        tvProviderCardTitle.setText("Application Under Review");
                        tvProviderCardMessage.setText(
                                "Your service provider application is waiting for admin approval."
                        );
                        tvProviderCardAction.setText("View Status");

                    } else if (providerStatus.equalsIgnoreCase("APPROVED")) {

                        tvProviderCardTitle.setText("Service Provider Dashboard");
                        tvProviderCardMessage.setText(
                                "Your business is approved. Manage your services and requests."
                        );
                        tvProviderCardAction.setText("Open →");

                    } else if (providerStatus.equalsIgnoreCase("REJECTED")) {

                        tvProviderCardTitle.setText("Application Rejected");
                        tvProviderCardMessage.setText(
                                "Your application was not approved. You can apply again."
                        );
                        tvProviderCardAction.setText("Apply Again →");

                    } else {

                        tvProviderCardTitle.setText("Become a Service Provider");
                        tvProviderCardMessage.setText(
                                "Register your business and offer roadside services"
                        );
                        tvProviderCardAction.setText("Register →");
                    }
                });
    }

    private void openProviderPage() {

        if (providerStatus == null || providerStatus.isEmpty()) {
            startActivity(new Intent(
                    HomeActivity.this,
                    ServiceProviderRegistrationActivity.class
            ));
            return;
        }

        if (providerStatus.equalsIgnoreCase("APPROVED")) {
            startActivity(new Intent(
                    HomeActivity.this,
                    ServiceProviderDashboardActivity.class
            ));
            return;
        }

        if (providerStatus.equalsIgnoreCase("PENDING")) {
            ToastMessage("Your application is waiting for admin approval.");
            return;
        }

        if (providerStatus.equalsIgnoreCase("REJECTED")) {
            startActivity(new Intent(
                    HomeActivity.this,
                    ServiceProviderRegistrationActivity.class
            ));
        }
    }

    private void ToastMessage(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void loadHomeMechanics() {

        if (userId == null) {
            mechanicList.clear();
            mechanicAdapter.notifyDataSetChanged();
            tvHomeMechanicsMessage.setText("Please log in to view available mechanics.");
            return;
        }

        tvHomeMechanicsMessage.setText("Loading available mechanics...");

        mechanicListener = db.collection("mechanics")
                .whereEqualTo("available", true)
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        mechanicList.clear();
                        mechanicAdapter.notifyDataSetChanged();
                        tvHomeMechanicsMessage.setText("Unable to load mechanics. Please try again.");
                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    mechanicList.clear();

                    for (DocumentSnapshot document : snapshot.getDocuments()) {

                        String name = document.getString("name");
                        String phone = document.getString("phone");
                        String specialization = document.getString("specialization");
                        String experience = document.getString("experience");
                        String vehicle = document.getString("vehicle");

                        Object ratingValue = document.get("rating");

                        double rating = ratingValue instanceof Number
                                ? ((Number) ratingValue).doubleValue()
                                : 0.0;

                        Boolean available = document.getBoolean("available");

                        if (name == null || name.trim().isEmpty()) {
                            continue;
                        }

                        mechanicList.add(new Mechanic(
                                document.getId(),
                                name,
                                phone == null ? "" : phone,
                                specialization == null ? "General Mechanic" : specialization,
                                experience == null ? "Not specified" : experience,
                                vehicle == null ? "Not specified" : vehicle,
                                rating,
                                available != null && available
                        ));
                    }

                    mechanicAdapter.notifyDataSetChanged();

                    if (mechanicList.isEmpty()) {
                        tvHomeMechanicsMessage.setText("No available mechanics found.");
                    } else {
                        tvHomeMechanicsMessage.setText(
                                mechanicList.size() + " available mechanics"
                        );
                    }
                });
    }

    private void loadHomeFavoriteIds() {

        if (userId == null) {
            return;
        }

        favoriteListener = db.collection("users")
                .document(userId)
                .collection("favoriteMechanics")
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null || snapshot == null) {
                        return;
                    }

                    favoriteIds.clear();

                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        favoriteIds.add(document.getId());
                    }

                    mechanicAdapter.notifyDataSetChanged();
                });
    }

    private void loadUpcomingBookings() {

        if (userId == null) {
            layoutUpcomingBookings.setVisibility(View.GONE);
            return;
        }

        layoutUpcomingBookings.setVisibility(View.VISIBLE);
        tvUpcomingBookingsMessage.setText("Loading your bookings...");

        bookingListener = db.collection("serviceRequests")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        upcomingBookingList.clear();
                        upcomingBookingAdapter.notifyDataSetChanged();
                        layoutUpcomingBookings.setVisibility(View.GONE);
                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    List<DocumentSnapshot> activeBookings = new ArrayList<>();

                    for (DocumentSnapshot document : snapshot.getDocuments()) {

                        String status = document.getString("status");

                        if (status == null) {
                            continue;
                        }

                        if (status.equalsIgnoreCase("Pending")
                                || status.equalsIgnoreCase("Assigned")
                                || status.equalsIgnoreCase("Accepted")
                                || status.equalsIgnoreCase("In Progress")) {

                            activeBookings.add(document);
                        }
                    }

                    Collections.sort(activeBookings, (first, second) -> {

                        com.google.firebase.Timestamp firstDate =
                                first.getTimestamp("createdAt");

                        com.google.firebase.Timestamp secondDate =
                                second.getTimestamp("createdAt");

                        if (firstDate == null && secondDate == null) {
                            return 0;
                        }

                        if (firstDate == null) {
                            return 1;
                        }

                        if (secondDate == null) {
                            return -1;
                        }

                        return secondDate.compareTo(firstDate);
                    });

                    upcomingBookingList.clear();

                    int count = Math.min(activeBookings.size(), 3);

                    for (int i = 0; i < count; i++) {
                        upcomingBookingList.add(activeBookings.get(i));
                    }

                    upcomingBookingAdapter.notifyDataSetChanged();

                    if (upcomingBookingList.isEmpty()) {
                        layoutUpcomingBookings.setVisibility(View.GONE);
                    } else {
                        layoutUpcomingBookings.setVisibility(View.VISIBLE);
                        rvUpcomingBookings.setVisibility(View.VISIBLE);
                        tvUpcomingBookingsMessage.setText("");
                    }
                });
    }

    private void updateLastUsed() {

        if (userId == null || userId.isEmpty()) {
            return;
        }

        db.collection("users")
                .document(userId)
                .set(
                        Collections.singletonMap(
                                "lastUsedAt",
                                FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                );
    }

    private void loadApprovedServiceProviders() {

        tvServiceProvidersMessage.setText("Loading available service providers...");

        serviceProviderListener = db.collection("serviceProviders")
                .whereEqualTo("verificationStatus", "APPROVED")
                .addSnapshotListener((snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {
                        tvServiceProvidersMessage.setText(
                                "Unable to load service providers."
                        );
                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    serviceProviderList.clear();

                    for (DocumentSnapshot document : snapshot.getDocuments()) {

                        Map<String, Object> provider = document.getData();

                        if (provider != null) {
                            serviceProviderList.add(provider);
                        }
                    }

                    serviceProviderAdapter.notifyDataSetChanged();

                    if (serviceProviderList.isEmpty()) {
                        tvServiceProvidersMessage.setText(
                                "No approved service providers available."
                        );
                    } else {
                        tvServiceProvidersMessage.setText(
                                serviceProviderList.size()
                                        + " service providers available"
                        );
                    }
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        updateLastUsed();
    }

    @Override
    protected void onDestroy() {

        if (mechanicListener != null) {
            mechanicListener.remove();
        }

        if (favoriteListener != null) {
            favoriteListener.remove();
        }

        if (bookingListener != null) {
            bookingListener.remove();
        }

        if (providerListener != null) {
            providerListener.remove();
        }

        if (serviceProviderListener != null) {
            serviceProviderListener.remove();
        }

        super.onDestroy();
    }
}
