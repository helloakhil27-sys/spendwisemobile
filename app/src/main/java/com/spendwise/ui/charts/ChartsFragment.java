package com.spendwise.ui.charts;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.*;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import com.spendwise.api.ApiClient;
import com.spendwise.databinding.FragmentChartsBinding;
import com.spendwise.model.Transaction;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.*;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;

public class ChartsFragment extends Fragment {

    private FragmentChartsBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentChartsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupChartUI();
        loadChartData();
    }

    // 🔥 Chart Styling
    private void setupChartUI() {
        BarChart chart = binding.barChart;

        chart.getDescription().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.animateY(1200);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.parseColor("#94a3b8"));
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setTextColor(Color.parseColor("#94a3b8"));
        leftAxis.setGridColor(Color.parseColor("#1e2145"));

        chart.getLegend().setTextColor(Color.WHITE);
    }

    // 🔥 Load Data (FIXED LOGIC)
    private void loadChartData() {

        ApiClient.getService().getTransactions().enqueue(new Callback<List<Transaction>>() {

            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    List<Transaction> all = response.body();

                    Calendar now = Calendar.getInstance();
                    int nowMonth = now.get(Calendar.MONTH) + 1;
                    int nowYear  = now.get(Calendar.YEAR);

                    String[] monthNames = {"","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};

                    List<String> labels = new ArrayList<>();
                    List<BarEntry> incomeEntries = new ArrayList<>();
                    List<BarEntry> expenseEntries = new ArrayList<>();

                    // 🔥 Loop last 6 months
                    for (int i = 5; i >= 0; i--) {

                        int idx = 5 - i;

                        int m = nowMonth - i;
                        int y = nowYear;

                        while (m <= 0) { m += 12; y--; }
                        while (m > 12) { m -= 12; y++; }

                        final int fm = m;
                        final int fy = y;

                        labels.add(monthNames[m] + "\n'" + (y % 100));

                        double income = 0;
                        double expense = 0;

                        // 🔥 Process all transactions
                        for (Transaction t : all) {

                            if (t.getDate() == null) continue;

                            int month = Integer.parseInt(t.getDate().substring(5, 7));
                            int year  = Integer.parseInt(t.getDate().substring(0, 4));

                            if (month != fm || year != fy) continue;

                            if ("INCOME".equalsIgnoreCase(t.getType())) {
                                income += t.getAmount();
                            }
                            else if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                                expense += t.getAmount();
                            }
                        }

                        incomeEntries.add(new BarEntry(idx, (float) income));
                        expenseEntries.add(new BarEntry(idx, (float) expense));
                    }

                    // 🔥 Build chart
                    buildChart(labels, incomeEntries, expenseEntries);
                    buildPieChart(all);
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    // 🔥 Chart Builder
    private void buildChart(List<String> labels,
                            List<BarEntry> incomeEntries,
                            List<BarEntry> expenseEntries) {

        BarDataSet incomeSet = new BarDataSet(incomeEntries, "Income");
        incomeSet.setColor(Color.parseColor("#34d399"));
        incomeSet.setValueTextColor(Color.WHITE);

        BarDataSet expenseSet = new BarDataSet(expenseEntries, "Expense");
        expenseSet.setColor(Color.parseColor("#fb7185"));
        expenseSet.setValueTextColor(Color.WHITE);

        float barWidth = 0.35f;
        float groupSpace = 0.25f;
        float barSpace = 0.05f;

        BarData data = new BarData(incomeSet, expenseSet);
        data.setBarWidth(barWidth);

        binding.barChart.setData(data);

        binding.barChart.getXAxis().setAxisMinimum(0f);
        binding.barChart.getXAxis().setAxisMaximum(labels.size());

        binding.barChart.groupBars(0f, groupSpace, barSpace);

        binding.barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.barChart.getXAxis().setLabelCount(labels.size());

        binding.barChart.invalidate();
    }

    private void buildPieChart(List<Transaction> all) {

        Map<String, Float> categoryMap = new HashMap<>();
        float totalExpense = 0f;

        // 🔥 Process data
        for (Transaction t : all) {
            if (!"EXPENSE".equalsIgnoreCase(t.getType())) continue;

            String category = t.getCategory();

            // Optional: shorten long labels
            if ("Food & Dining".equalsIgnoreCase(category)) {
                category = "Food";
            }

            float amount = (float) t.getAmount();
            totalExpense += amount;

            categoryMap.put(category,
                    categoryMap.getOrDefault(category, 0f) + amount);
        }

        // 🔥 Entries
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        // 🎨 Premium dark UI palette
        int[] palette = {
                Color.parseColor("#6366F1"), // Indigo
                Color.parseColor("#F43F5E"), // Rose
                Color.parseColor("#10B981"), // Emerald
                Color.parseColor("#F59E0B"), // Amber
                Color.parseColor("#06B6D4"), // Cyan
                Color.parseColor("#A855F7")  // Purple
        };

        int i = 0;
        for (Map.Entry<String, Float> e : categoryMap.entrySet()) {
            entries.add(new PieEntry(e.getValue(), e.getKey()));
            colors.add(palette[i % palette.length]);
            i++;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        // ✨ Small visual polish
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(8f);

        binding.pieChart.setData(new PieData(dataSet));

        // 🔥 Chart styling
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.animateY(1400);
        binding.pieChart.setDrawEntryLabels(false);

        // 🔥 Donut styling (balanced thickness)
        binding.pieChart.setHoleRadius(65f);
        binding.pieChart.setTransparentCircleRadius(70f);
        binding.pieChart.setHoleColor(Color.parseColor("#0f172a"));

        // 🔥 Center text with hierarchy
        binding.pieChart.setDrawCenterText(true);

        String text = "₹ " + String.format("%,d", (int) totalExpense) + "\nTotal Spent";
        SpannableString centerText = new SpannableString(text);

        int split = text.indexOf("\n");

        // Bigger amount
        centerText.setSpan(new RelativeSizeSpan(1.6f), 0, split, 0); // bigger amount
        centerText.setSpan(new RelativeSizeSpan(0.7f), split, text.length(), 0); // smaller label
        binding.pieChart.setCenterText(centerText);
        binding.pieChart.setCenterTextColor(Color.WHITE);
        binding.pieChart.setCenterTextRadiusPercent(90f);
        binding.pieChart.setExtraOffsets(8f, 0f, 8f, 16f);

        // 🔥 Spacing
        binding.pieChart.setExtraOffsets(8f, 8f, 8f, 24f);

        // 🔥 Legend (clean + properly spaced)
        Legend legend = binding.pieChart.getLegend();

        legend.setTextColor(Color.parseColor("#E2E8F0"));
        legend.setTextSize(10f);

        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setFormSize(10f);
        legend.setFormToTextSpace(4f);

// 🔥 CRITICAL FIX
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setDrawInside(false);

// 🔥 FORCE WRAPPING
        legend.setWordWrapEnabled(true);
        legend.setMaxSizePercent(0.8f);   // ← THIS is key (forces 2 lines)

// 🔥 REDUCE spacing so items fit better
        legend.setXEntrySpace(10f);
        legend.setYEntrySpace(8f);

        binding.pieChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}