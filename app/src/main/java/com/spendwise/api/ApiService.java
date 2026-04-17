package com.spendwise.api;

import com.spendwise.model.Transaction;
import com.spendwise.model.Budget;
import com.spendwise.model.Debt;
import com.spendwise.model.SavingsGoal;

import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;
import java.util.Map;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Body;


public interface ApiService {

    // ✅ TRANSACTIONS (MAIN EXPENSE SYSTEM)
    @GET("transactions")
    Call<List<Transaction>> getTransactions();
    @POST("transactions")
    Call<Transaction> createTransaction(@Body Transaction transaction);
    @DELETE("transactions/{id}")
    Call<Void> deleteTransaction(@Path("id") long id);
    @PUT("transactions/{id}")
    Call<Transaction> updateTransaction(@Path("id") long id, @Body Transaction transaction);

    // ✅ BUDGETS
    @GET("budgets/month/{month}/{year}")
    Call<List<Budget>> getBudgets(@Path("month") int month, @Path("year") int year);

    @POST("budgets")
    Call<Budget> createBudget(@Body Budget budget);

    @DELETE("budgets/{id}")
    Call<Void> deleteBudget(@Path("id") long id);

    // ✅ DEBTS
    @GET("debts")
    Call<List<Debt>> getDebts();

    @POST("debts")
    Call<Debt> createDebt(@Body Debt debt);

    @PATCH("debts/{id}/settle")
    Call<Debt> settleDebt(@Path("id") long id);

    @DELETE("debts/{id}")
    Call<Void> deleteDebt(@Path("id") long id);

    // (Optional - only if exists in backend)
    @GET("goals")
    Call<List<SavingsGoal>> getGoals();
    // SAVINGS GOALS

    @POST("goals")
    Call<SavingsGoal> createGoal(@Body SavingsGoal goal);

    @PATCH("goals/{id}/add")
    Call<SavingsGoal> addToGoal(@Path("id") long id, @Body Map<String, Double> body);

    @DELETE("goals/{id}")
    Call<Void> deleteGoal(@Path("id") long id);
}