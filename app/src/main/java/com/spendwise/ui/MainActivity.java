package com.spendwise.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.spendwise.R;
import com.spendwise.api.ApiClient;
import com.spendwise.databinding.ActivityMainBinding;
import com.spendwise.model.Transaction;
import com.spendwise.util.NetworkUtils;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Navigation setup
        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        NavController navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNav, navController);

        // Check backend connection
        checkServerConnection();
    }

    private void checkServerConnection() {

        // Check internet first
        if (!NetworkUtils.isConnected(this)) {
            binding.serverStatusBar.setVisibility(View.VISIBLE);
            binding.tvServerStatus.setText("No internet connection");
            return;
        }

        // Ping backend using existing API
        ApiClient.getService().getTransactions().enqueue(new Callback<List<Transaction>>() {

            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        binding.serverStatusBar.setVisibility(View.GONE);
                    } else {
                        binding.serverStatusBar.setVisibility(View.VISIBLE);
                        binding.tvServerStatus.setText("Server error: " + response.code());
                    }
                });
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                runOnUiThread(() -> {
                    binding.serverStatusBar.setVisibility(View.VISIBLE);
                    binding.tvServerStatus.setText("Cannot reach server. Start Spring Boot backend.");
                });
            }
        });
    }
}