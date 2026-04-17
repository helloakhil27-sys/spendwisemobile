package com.spendwise.ui.budget;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import com.spendwise.R;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.spendwise.api.ApiClient;
import com.spendwise.databinding.FragmentBudgetBinding;
import com.spendwise.model.Budget;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.time.LocalDate;
import java.util.*;
import com.spendwise.model.Budget;

public class BudgetFragment extends Fragment {

    private FragmentBudgetBinding binding;
    private int month, year;
    private Map<String, Double> categorySpend = new HashMap<>();

    private static final String[] CATEGORIES = {"Food & Dining","Transportation","Shopping",
        "Entertainment","Health & Fitness","Bills & Utilities","Education","Travel",
        "Rent & Housing","Savings","Investment","Other"};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentBudgetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        month = LocalDate.now().getMonthValue();
        year  = LocalDate.now().getYear();

        binding.spBudgetCategory.setAdapter(new ArrayAdapter<>(requireContext(),
            android.R.layout.simple_spinner_dropdown_item, CATEGORIES));

        binding.btnSetBudget.setOnClickListener(v -> {
            String cat = CATEGORIES[binding.spBudgetCategory.getSelectedItemPosition()];
            String limitStr = binding.etBudgetLimit.getText().toString().trim();
            if (limitStr.isEmpty()) { Toast.makeText(getContext(), "Enter a limit", Toast.LENGTH_SHORT).show(); return; }
            Budget b = new Budget(cat, Double.parseDouble(limitStr), month, year);
            ApiClient.getService().createBudget(b).enqueue(new Callback<Budget>() {
                @Override public void onResponse(Call<Budget> call, Response<Budget> r) {
                    if (r.isSuccessful()) { binding.etBudgetLimit.setText(""); loadBudgets(); }
                }
                @Override public void onFailure(Call<Budget> call, Throwable t) {
                    Toast.makeText(getContext(), "Failed to set budget", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Load spending data then budgets
        ApiClient.getService().getBudgets(month, year)
                .enqueue(new Callback<List<Budget>>() {

                    @Override
                    public void onResponse(Call<List<Budget>> call, Response<List<Budget>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<Budget> budgets = response.body();

                            double totalBudget = 0;

                            for (Budget b : budgets) {
                                totalBudget += b.getLimitAmount();
                            }

                            // Example UI updates
                            binding.tvTotalBudget.setText("Rs. " + totalBudget);

                            // You can also update RecyclerView here if needed
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Budget>> call, Throwable t) {
                        t.printStackTrace();
                    }
                });
    }

    private void loadBudgets() {
        ApiClient.getService().getBudgets(month, year).enqueue(new Callback<List<Budget>>() {
            @Override public void onResponse(Call<List<Budget>> call, Response<List<Budget>> r) {
                if (r.isSuccessful() && r.body() != null) buildBudgetCards(r.body());
            }
            @Override public void onFailure(Call<List<Budget>> call, Throwable t) {}
        });
    }

    private void buildBudgetCards(List<Budget> budgets) {
        binding.llBudgetCards.removeAllViews();
        if (budgets.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText("No budgets set for this month");
            empty.setTextColor(Color.parseColor("#4b5280"));
            empty.setPadding(16,16,16,16);
            binding.llBudgetCards.addView(empty); return;
        }
        for (Budget b : budgets) {
            double spent = categorySpend.getOrDefault(b.getCategory(), 0.0);
            double pct = b.getLimitAmount() > 0 ? Math.min((spent/b.getLimitAmount())*100, 100) : 0;
            String color = pct >= 90 ? "#fb7185" : pct >= 65 ? "#fbbf24" : "#34d399";

            View card = getLayoutInflater().inflate(R.layout.item_budget_card, binding.llBudgetCards, false);
            ((TextView)card.findViewById(R.id.tvBudgetCat)).setText(b.getCategory());
            ((TextView)card.findViewById(R.id.tvBudgetAmt)).setText(
                String.format("Rs.%.0f / Rs.%.0f", spent, b.getLimitAmount()));
            ProgressBar pb = card.findViewById(R.id.progressBudget);
            pb.setMax(100); pb.setProgress((int) pct);
            ((TextView)card.findViewById(R.id.tvBudgetPct)).setText(String.format("%.0f%% used", pct));
            ((TextView)card.findViewById(R.id.tvBudgetPct)).setTextColor(Color.parseColor(color));
            binding.llBudgetCards.addView(card);
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
