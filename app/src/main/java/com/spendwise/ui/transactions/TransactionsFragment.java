package com.spendwise.ui.transactions;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextWatcher;
import android.text.Editable;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.spendwise.adapter.TransactionAdapter;
import com.spendwise.api.ApiClient;
import com.spendwise.databinding.FragmentTransactionsBinding;
import com.spendwise.model.Transaction;

import java.util.*;
import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

public class TransactionsFragment extends Fragment {

    private FragmentTransactionsBinding binding;
    private List<Transaction> fullList = new ArrayList<>();
    private TransactionAdapter adapter;
    private List<Transaction> transactions = new ArrayList<>();
    private int currentMonth, currentYear;
    private String selectedDate;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentTransactionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH) + 1;
        currentYear = cal.get(Calendar.YEAR);

        selectedDate = currentYear + "-" +
                String.format("%02d", currentMonth) + "-" +
                String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));

        adapter = new TransactionAdapter(transactions, this::showEditDialog, this::confirmDelete);
        binding.recyclerTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerTransactions.setAdapter(adapter);

        binding.btnPrevMonth.setOnClickListener(v -> { adjustMonth(-1); loadTransactions(); });
        binding.btnNextMonth.setOnClickListener(v -> { adjustMonth(1); loadTransactions(); });
        binding.fabAdd.setOnClickListener(v -> showAddDialog(null));
        ItemTouchHelper helper = new ItemTouchHelper(
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

                    @Override
                    public boolean onMove(RecyclerView recyclerView,
                                          RecyclerView.ViewHolder viewHolder,
                                          RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {

                        int position = viewHolder.getAdapterPosition();

                        // 🔥 IMPORTANT: use adapter data, not fullList directly
                        Transaction t = adapter.getItem(position);

                        confirmDelete(t);
                    }
                }
        );

        helper.attachToRecyclerView(binding.recyclerTransactions);

        // 🔥 FILTER SETUP
        setupFilters();

        loadTransactions();
    }

    private void setupFilters() {
        String[] types = {"All", "EXPENSE", "INCOME"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_dropdown_item,
                types
        );

        binding.spFilterType.setAdapter(spinnerAdapter);

        // Search
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            public void afterTextChanged(Editable s) {}
        });

        // Spinner
        binding.spFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void applyFilters() {
        String query = binding.etSearch.getText().toString().toLowerCase();
        String selectedType = binding.spFilterType.getSelectedItem().toString();

        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : fullList) {

            boolean matchesSearch =
                    t.getTitle().toLowerCase().contains(query) ||
                            t.getCategory().toLowerCase().contains(query);

            boolean matchesType =
                    selectedType.equals("All") ||
                            t.getType().equalsIgnoreCase(selectedType);

            if (matchesSearch && matchesType) {
                filtered.add(t);
            }
        }

        adapter.setData(filtered);
    }

    private void adjustMonth(int d) {
        currentMonth += d;
        if (currentMonth > 12) { currentMonth = 1; currentYear++; }
        if (currentMonth < 1)  { currentMonth = 12; currentYear--; }
    }

    private void loadTransactions() {
        String[] names = {"","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        binding.tvMonthYear.setText(names[currentMonth] + " " + currentYear);
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getService().getTransactions().enqueue(new Callback<List<Transaction>>() {

            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {

                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    fullList = response.body();
                    applyFilters(); // 🔥 APPLY FILTER HERE
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDialog(Transaction existing) {
        if (getContext() == null) return;

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        String[] types = {"EXPENSE", "INCOME"};

        Spinner spType = new Spinner(getContext());
        spType.setAdapter(new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, types));
        layout.addView(spType);

        EditText etTitle = new EditText(getContext());
        etTitle.setHint("Title");
        layout.addView(etTitle);

        EditText etAmount = new EditText(getContext());
        etAmount.setHint("Amount");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmount);

        String[] categories = {"Food & Dining","Transportation","Shopping","Education","Other"};
        Spinner spCategory = new Spinner(getContext());
        spCategory.setAdapter(new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, categories));
        layout.addView(spCategory);

        Button btnDate = new Button(getContext());
        btnDate.setText("Date: " + selectedDate);
        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (dp, y, m, d) -> {
                selectedDate = y + "-" +
                        String.format("%02d", m+1) + "-" +
                        String.format("%02d", d);
                btnDate.setText("Date: " + selectedDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        layout.addView(btnDate);

        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etAmount.setText(String.valueOf(existing.getAmount()));
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(existing != null ? "Edit Transaction" : "New Transaction")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String title = etTitle.getText().toString().trim();
                    String amtStr = etAmount.getText().toString().trim();

                    if (title.isEmpty() || amtStr.isEmpty()) {
                        Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Transaction t = existing != null ? existing : new Transaction();

                    t.setTitle(title);
                    t.setAmount(Double.parseDouble(amtStr));
                    t.setCategory(categories[spCategory.getSelectedItemPosition()]);
                    t.setDate(selectedDate);
                    t.setType(types[spType.getSelectedItemPosition()]);
                    t.setNotes("");

                    Call<Transaction> call = existing != null
                            ? ApiClient.getService().updateTransaction(existing.getId(), t)
                            : ApiClient.getService().createTransaction(t);

                    call.enqueue(new Callback<Transaction>() {
                        @Override
                        public void onResponse(Call<Transaction> c, Response<Transaction> r) {
                            if (r.isSuccessful()) {
                                Toast.makeText(getContext(), "Saved!", Toast.LENGTH_SHORT).show();
                                loadTransactions();
                            }
                        }

                        @Override
                        public void onFailure(Call<Transaction> c, Throwable t) {
                            Toast.makeText(getContext(), "Error saving", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog(Transaction t) {
        showAddDialog(t);
    }

    private void confirmDelete(Transaction t) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete")
                .setMessage("Delete " + t.getTitle() + "?")
                .setPositiveButton("Yes", (d, w) ->
                        ApiClient.getService().deleteTransaction(t.getId()).enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                                loadTransactions();
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Toast.makeText(getContext(), "Delete failed", Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}