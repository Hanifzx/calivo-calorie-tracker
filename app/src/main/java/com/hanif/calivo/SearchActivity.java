package com.hanif.calivo;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hanif.calivo.adapter.FoodSearchAdapter;
import com.hanif.calivo.model.FoodItem;
import com.hanif.calivo.model.FoodSearchResponse;
import com.hanif.calivo.network.ApiClient;
import com.hanif.calivo.network.FatSecretApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity implements FoodSearchAdapter.OnItemClickListener {

    public static final String EXTRA_FOOD_NAME = "extra_food_name";
    public static final String EXTRA_SERVING = "extra_serving";
    public static final String EXTRA_CALORIES = "extra_calories";
    public static final String EXTRA_PROTEIN = "extra_protein";
    public static final String EXTRA_CARBS = "extra_carbs";
    public static final String EXTRA_FAT = "extra_fat";

    private EditText etSearch;
    private RecyclerView rvResults;
    private ProgressBar progressLoading;
    private LinearLayout layoutEmpty, layoutError;
    private TextView tvEmptyMessage;

    private FoodSearchAdapter adapter;
    private List<FoodItem> foodList = new ArrayList<>();
    private FatSecretApiService apiService;
    private String lastQuery = "";
    private Call<FoodSearchResponse> currentCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        etSearch = findViewById(R.id.et_search);
        rvResults = findViewById(R.id.rv_search_results);
        progressLoading = findViewById(R.id.progress_loading);
        layoutEmpty = findViewById(R.id.layout_empty);
        layoutError = findViewById(R.id.layout_error);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);

        // Back button
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        // Retry button
        findViewById(R.id.btn_retry).setOnClickListener(v -> {
            if (!lastQuery.isEmpty()) performSearch(lastQuery);
        });

        // Setup RecyclerView
        adapter = new FoodSearchAdapter(this, foodList, this);
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        apiService = ApiClient.getApiService();

        // Search on typing (with debounce via TextWatcher)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.length() >= 2) {
                    performSearch(query);
                } else if (query.isEmpty()) {
                    showEmptyState(getString(R.string.empty_search));
                }
            }
        });

        // Also trigger search on keyboard "search" action
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText().toString().trim();
                if (!query.isEmpty()) performSearch(query);
                return true;
            }
            return false;
        });
    }

    private void performSearch(String query) {
        lastQuery = query;
        // Cancel previous call if running
        if (currentCall != null) currentCall.cancel();

        showLoading();

        currentCall = apiService.searchFood(query);
        currentCall.enqueue(new Callback<FoodSearchResponse>() {
            @Override
            public void onResponse(Call<FoodSearchResponse> call, Response<FoodSearchResponse> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null
                        && response.body().getFoods() != null
                        && response.body().getFoods().getFood() != null) {

                    List<FoodItem> results = response.body().getFoods().getFood();
                    if (results.isEmpty()) {
                        showEmptyState(getString(R.string.no_results));
                    } else {
                        showResults(results);
                    }
                } else {
                    showError();
                }
            }

            @Override
            public void onFailure(Call<FoodSearchResponse> call, Throwable t) {
                if (call.isCanceled()) return;
                showError();
            }
        });
    }

    private void showLoading() {
        progressLoading.setVisibility(View.VISIBLE);
        rvResults.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
    }

    private void showResults(List<FoodItem> results) {
        progressLoading.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        rvResults.setVisibility(View.VISIBLE);
        foodList.clear();
        foodList.addAll(results);
        adapter.notifyDataSetChanged();
    }

    private void showEmptyState(String message) {
        progressLoading.setVisibility(View.GONE);
        rvResults.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        tvEmptyMessage.setText(message);
    }

    private void showError() {
        progressLoading.setVisibility(View.GONE);
        rvResults.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.VISIBLE);
    }

    /**
     * Called when user taps a food item → open DetailActivity with parsed data.
     */
    @Override
    public void onItemClick(FoodItem item) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(EXTRA_FOOD_NAME, item.getFoodName());
        intent.putExtra(EXTRA_SERVING, item.getServing());
        intent.putExtra(EXTRA_CALORIES, item.getCalories());
        intent.putExtra(EXTRA_PROTEIN, item.getProtein());
        intent.putExtra(EXTRA_CARBS, item.getCarbs());
        intent.putExtra(EXTRA_FAT, item.getFat());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentCall != null) currentCall.cancel();
    }
}
