
package com.example.roadsideassistance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class HomeServiceProviderAdapter extends RecyclerView.Adapter<HomeServiceProviderAdapter.ProviderViewHolder> {

    private final List<Map<String, Object>> providerList;

    public HomeServiceProviderAdapter(List<Map<String, Object>> providerList) {
        this.providerList = providerList;
    }

    @NonNull
    @Override
    public ProviderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_home_service_provider, parent, false);

        return new ProviderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProviderViewHolder holder, int position) {

        Map<String, Object> provider = providerList.get(position);

        String businessName = String.valueOf(provider.get("businessName"));
        String providerName = String.valueOf(provider.get("providerName"));
        String city = String.valueOf(provider.get("city"));

        holder.tvBusiness.setText(businessName);
        holder.tvName.setText("Provider: " + providerName);
        holder.tvCity.setText("Location: " + city);

        Object servicesObject = provider.get("services");

        if (servicesObject instanceof List) {
            List<?> services = (List<?>) servicesObject;
            holder.tvServices.setText("Services: " + android.text.TextUtils.join(", ", services));
        } else {
            holder.tvServices.setText("Services not available");
        }

        Object chargesObject = provider.get("serviceCharges");

        if (chargesObject instanceof Map) {

            Map<?, ?> charges = (Map<?, ?>) chargesObject;
            StringBuilder chargeText = new StringBuilder();

            for (Map.Entry<?, ?> entry : charges.entrySet()) {
                chargeText.append(entry.getKey())
                        .append(": ₹")
                        .append(entry.getValue())
                        .append("\n");
            }

            holder.tvCharges.setText(chargeText.toString());

        } else {
            holder.tvCharges.setText("Charges not available");
        }
    }

    @Override
    public int getItemCount() {
        return providerList.size();
    }

    public static class ProviderViewHolder extends RecyclerView.ViewHolder {

        TextView tvBusiness;
        TextView tvName;
        TextView tvCity;
        TextView tvServices;
        TextView tvCharges;

        public ProviderViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBusiness = itemView.findViewById(R.id.tvHomeProviderBusiness);
            tvName = itemView.findViewById(R.id.tvHomeProviderName);
            tvCity = itemView.findViewById(R.id.tvHomeProviderCity);
            tvServices = itemView.findViewById(R.id.tvHomeProviderServices);
            tvCharges = itemView.findViewById(R.id.tvHomeProviderCharges);
        }
    }
}
