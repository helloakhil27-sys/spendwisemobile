package com.spendwise.ui.debt;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import com.spendwise.R;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.spendwise.api.ApiClient;
import com.spendwise.databinding.FragmentDebtBinding;
import com.spendwise.model.Debt;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class DebtFragment extends Fragment {

    private FragmentDebtBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDebtBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnAddDebt.setOnClickListener(v -> {
            String name = binding.etDebtName.getText().toString().trim();
            String amtStr = binding.etDebtAmount.getText().toString().trim();
            if (name.isEmpty() || amtStr.isEmpty()) {
                Toast.makeText(getContext(), "Name and amount required", Toast.LENGTH_SHORT).show(); return;
            }
            String type = binding.chipGroupDebtType.getCheckedChipId() == binding.chipOwedToMe.getId() ? "OWED" : "OWE";
            Debt d = new Debt(); d.setName(name); d.setAmount(Double.parseDouble(amtStr));
            d.setType(type); 

            ApiClient.getService().createDebt(d).enqueue(new Callback<Debt>() {
                @Override public void onResponse(Call<Debt> call, Response<Debt> r) {
                    if (r.isSuccessful()) {
                        binding.etDebtName.setText(""); binding.etDebtAmount.setText("");
                        loadDebts();
                    }
                }
                @Override public void onFailure(Call<Debt> call, Throwable t) {
                    Toast.makeText(getContext(), "Failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
        loadDebts();
    }

    private void loadDebts() {
        ApiClient.getService().getDebts().enqueue(new Callback<List<Debt>>() {
            @Override public void onResponse(Call<List<Debt>> call, Response<List<Debt>> r) {
                if (r.isSuccessful() && r.body() != null) buildDebtCards(r.body());
            }
            @Override public void onFailure(Call<List<Debt>> call, Throwable t) {}
        });
    }

    private void buildDebtCards(List<Debt> debts) {
        binding.llDebts.removeAllViews();
        double owe = 0, owed = 0;
        for (Debt d : debts) {
            if (!d.isSettled()) {
                if ("OWE".equals(d.getType())) owe += d.getAmount();
                else owed += d.getAmount();
            }
            View card = getLayoutInflater().inflate(R.layout.item_debt_card, binding.llDebts, false);
            ((TextView)card.findViewById(R.id.tvDebtName)).setText(d.getName());
            ((TextView)card.findViewById(R.id.tvDebtAmt)).setText(String.format("Rs. %,.2f", d.getAmount()));
            ((TextView)card.findViewById(R.id.tvDebtAmt)).setTextColor(
                Color.parseColor("OWE".equals(d.getType()) ? "#fb7185" : "#34d399"));
            ((TextView)card.findViewById(R.id.tvDebtType)).setText("OWE".equals(d.getType()) ? "I OWE" : "OWED TO ME");
            card.setAlpha(d.isSettled() ? 0.4f : 1f);
            if (!d.isSettled()) {
                card.findViewById(R.id.btnSettle).setOnClickListener(v ->
                    ApiClient.getService().settleDebt(d.getId()).enqueue(new Callback<Debt>() {
                        @Override public void onResponse(Call<Debt> c, Response<Debt> re) { loadDebts(); }
                        @Override public void onFailure(Call<Debt> c, Throwable t) {}
                    }));
            } else { card.findViewById(R.id.btnSettle).setVisibility(View.GONE); }
            card.findViewById(R.id.btnDeleteDebt).setOnClickListener(v ->
                ApiClient.getService().deleteDebt(d.getId()).enqueue(new Callback<Void>() {
                    @Override public void onResponse(Call<Void> c, Response<Void> re) { loadDebts(); }
                    @Override public void onFailure(Call<Void> c, Throwable t) {}
                }));
            binding.llDebts.addView(card);
        }
        binding.tvTotalOwe.setText(String.format("Rs. %,.2f", owe));
        binding.tvTotalOwed.setText(String.format("Rs. %,.2f", owed));
        binding.tvDebtNet.setText(String.format("Rs. %,.2f", owed - owe));
        binding.tvDebtNet.setTextColor(Color.parseColor(owed >= owe ? "#34d399" : "#fb7185"));
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
