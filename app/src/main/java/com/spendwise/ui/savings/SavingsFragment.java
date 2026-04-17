package com.spendwise.ui.savings;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;


import com.spendwise.R;
import androidx.fragment.app.Fragment;
import com.spendwise.databinding.FragmentSavingsBinding;
import com.spendwise.model.SavingsGoal;
import com.spendwise.util.GoalRepository;

import java.util.*;

public class SavingsFragment extends Fragment {

    private FragmentSavingsBinding binding;
    private GoalRepository repo;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSavingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repo = new GoalRepository(requireContext());

        binding.btnAddGoal.setOnClickListener(v -> {

            String name = binding.etGoalName.getText().toString().trim();
            String amountStr = binding.etGoalTarget.getText().toString().trim();

            if (name.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(getContext(), "Enter valid details", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);

            repo.saveGoal(name, amount);

            binding.etGoalName.setText("");
            binding.etGoalTarget.setText("");

            loadGoals();
        });

        loadGoals();
    }

    private void loadGoals() {
        List<SavingsGoal> goals = repo.getGoals();
        buildGoalCards(goals);
    }

    private void buildGoalCards(List<SavingsGoal> goals) {

        binding.llGoals.removeAllViews();

        double totalTarget = 0, totalSaved = 0;

        for (SavingsGoal g : goals) {

            totalTarget += g.getTargetAmount();
            totalSaved += g.getSavedAmount();

            View card = getLayoutInflater().inflate(R.layout.item_goal_card, binding.llGoals, false);

            ((TextView) card.findViewById(R.id.tvGoalName)).setText(g.getName());

            int pct = g.getProgressPercent();

            TextView tvPct = card.findViewById(R.id.tvGoalPct);
            tvPct.setText(pct + "%");
            tvPct.setTextColor(Color.parseColor("#6c5dd3"));

            ((TextView) card.findViewById(R.id.tvGoalAmt)).setText(
                    String.format("Rs. %,.0f saved of Rs. %,.0f",
                            g.getSavedAmount(),
                            g.getTargetAmount())
            );

            ProgressBar pb = card.findViewById(R.id.progressGoal);
            pb.setMax(100);
            pb.setProgress(pct);

            // ✅ ADD MONEY
            card.findViewById(R.id.btnAddToGoal).setOnClickListener(v -> {

                EditText et = new EditText(getContext());
                et.setHint("Amount (Rs.)");
                et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

                new android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Add to " + g.getName())
                        .setView(et)
                        .setPositiveButton("Add", (d, w) -> {

                            String val = et.getText().toString().trim();
                            if (val.isEmpty()) return;

                            double amt = Double.parseDouble(val);

                            repo.addToGoal((int) g.getId(), amt);
                            loadGoals();

                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            // ✅ DELETE
            card.findViewById(R.id.btnDeleteGoal).setOnClickListener(v -> {
                repo.deleteGoal((int) g.getId());
                loadGoals();
            });

            binding.llGoals.addView(card);
        }

        // ✅ TOTALS
        binding.tvTotalSaved.setText(String.format("Rs. %,.0f", totalSaved));
        binding.tvTotalTarget.setText(String.format("Rs. %,.0f", totalTarget));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}