package com.spendwise.ui.dashboard;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;
import com.spendwise.api.ApiClient;
import com.spendwise.databinding.FragmentDashboardBinding;
import com.spendwise.model.Transaction;

import java.time.LocalDate;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private int currentMonth, currentYear;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentMonth = LocalDate.now().getMonthValue();
        currentYear = LocalDate.now().getYear();

        setupPieChart();
        loadSummary();

        binding.btnPrevMonth.setOnClickListener(v -> {
            adjustMonth(-1);
            loadSummary();
        });

        binding.btnNextMonth.setOnClickListener(v -> {
            adjustMonth(1);
            loadSummary();
        });
    }

    private void adjustMonth(int delta) {
        currentMonth += delta;
        if (currentMonth > 12) {
            currentMonth = 1;
            currentYear++;
        }
        if (currentMonth < 1) {
            currentMonth = 12;
            currentYear--;
        }
    }

    private void setupPieChart() {
        PieChart chart = binding.pieChart;
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.parseColor("#13152a"));
        chart.setHoleRadius(55f);
        chart.setTransparentCircleRadius(60f);
        chart.setDrawCenterText(true);
        chart.setCenterTextColor(Color.WHITE);
        chart.setCenterTextSize(14f);
        chart.getLegend().setTextColor(Color.parseColor("#94a3b8"));
        chart.setNoDataText("No Transaction data");
        chart.setNoDataTextColor(Color.parseColor("#4b5280"));
    }

    private void loadSummary() {
        String[] monthNames = {"","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        binding.tvMonthYear.setText(monthNames[currentMonth] + " " + currentYear);
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getService().getTransactions().enqueue(new Callback<List<Transaction>>() {

            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {

                    List<Transaction> list = response.body();

                    double income = 0;
                    double expense = 0;

                    Map<String, Float> categoryMap = new HashMap<>();

                    for (Transaction t : list) {

                        // Optional: filter by month/year
                        if (t.getDate() != null && t.getDate().length() >= 7) {
                            int month = Integer.parseInt(t.getDate().substring(5, 7));
                            int year = Integer.parseInt(t.getDate().substring(0, 4));
                            if (month != currentMonth || year != currentYear) continue;
                        }

                        if ("INCOME".equalsIgnoreCase(t.getType())) {
                            income += t.getAmount();
                        } else {
                            expense += t.getAmount();

                            // Category aggregation for pie chart
                            String cat = t.getCategory();
                            float amt = (float) t.getAmount();
                            categoryMap.put(cat, categoryMap.getOrDefault(cat, 0f) + amt);
                        }
                    }

                    double balance = income - expense;

                    // UI updates
                    binding.tvIncome.setText("Rs. " + String.format("%,.2f", income));
                    binding.tvTransaction.setText("Rs. " + String.format("%,.2f", expense));
                    binding.tvBalance.setText("Rs. " + String.format("%,.2f", balance));
                    binding.tvTxCount.setText(list.size() + " transactions");

                    binding.tvBalance.setTextColor(
                            Color.parseColor(balance >= 0 ? "#34d399" : "#fb7185")
                    );

                    // PIE CHART
                    if (!categoryMap.isEmpty()) {
                        List<PieEntry> entries = new ArrayList<>();
                        List<Integer> colors = new ArrayList<>();

                        int[] palette = {
                                0xFF6c5dd3, 0xFFfb7185, 0xFF34d399,
                                0xFFfbbf24, 0xFF06b6d4, 0xFFec4899, 0xFFa78bfa
                        };

                        int i = 0;
                        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
                            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
                            colors.add(palette[i % palette.length]);
                            i++;
                        }

                        PieDataSet dataSet = new PieDataSet(entries, "");
                        dataSet.setColors(colors);
                        dataSet.setValueTextColor(Color.WHITE);
                        dataSet.setValueTextSize(11f);
                        dataSet.setSliceSpace(2f);

                        binding.pieChart.setCenterText("Expenses");
                        binding.pieChart.setData(new PieData(dataSet));
                        binding.pieChart.invalidate();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.tvBalance.setText("Server offline");
                binding.tvBalance.setTextColor(Color.parseColor("#fb7185"));
                t.printStackTrace();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}