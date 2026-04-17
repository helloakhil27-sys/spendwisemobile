package com.spendwise.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.spendwise.model.SavingsGoal;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class GoalRepository {

    private SharedPreferences prefs;

    public GoalRepository(Context context) {
        prefs = context.getSharedPreferences("goals", Context.MODE_PRIVATE);
    }

    // 🔁 Get stored JSON array
    private JSONArray getArray() throws Exception {
        String data = prefs.getString("goal_list", "[]");
        return new JSONArray(data);
    }

    // 💾 Save JSON array
    private void saveArray(JSONArray array) {
        prefs.edit().putString("goal_list", array.toString()).apply();
    }

    // ✅ Create new goal
    public void saveGoal(String name, double target) {
        try {
            JSONArray array = getArray();

            JSONObject obj = new JSONObject();
            obj.put("name", name);
            obj.put("target", target);
            obj.put("saved", 0);

            array.put(obj);

            saveArray(array);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 📥 Get all goals
    public List<SavingsGoal> getGoals() {
        List<SavingsGoal> list = new ArrayList<>();

        try {
            JSONArray array = getArray();

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                SavingsGoal g = new SavingsGoal(
                        obj.getString("name"),
                        obj.getDouble("target")
                );

                g.setSavedAmount(obj.getDouble("saved"));
                g.setId(i); // index used as ID

                list.add(g);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ➕ Add money to goal
    public void addToGoal(int index, double amount) {
        try {
            JSONArray array = getArray();

            JSONObject obj = array.getJSONObject(index);

            double saved = obj.getDouble("saved");
            obj.put("saved", saved + amount);

            saveArray(array);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ❌ Delete goal
    public void deleteGoal(int index) {
        try {
            JSONArray array = getArray();

            JSONArray newArray = new JSONArray();

            for (int i = 0; i < array.length(); i++) {
                if (i != index) {
                    newArray.put(array.getJSONObject(i));
                }
            }

            saveArray(newArray);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}