package com.hanif.calivo;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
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
    private View layoutEmpty;
    private View layoutError;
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

        // ── Bind Views ────────────────────────────────────────────────────────
        etSearch = findViewById(R.id.et_search);
        rvResults = findViewById(R.id.rv_search_results);
        progressLoading = findViewById(R.id.progress_loading);
        layoutEmpty = findViewById(R.id.layout_empty);
        layoutError = findViewById(R.id.layout_error);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);

        // ── Back button ───────────────────────────────────────────────────────
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        android.widget.ImageView ivBarcode = findViewById(R.id.iv_barcode_scanner);
        if (ivBarcode != null) {
            ivBarcode.setOnClickListener(v -> showPremiumPromoDialog());
        }

        // ── Retry button ──────────────────────────────────────────────────────
        findViewById(R.id.btn_retry).setOnClickListener(v -> {
            if (!lastQuery.isEmpty())
                performSearch(lastQuery);
        });

        // ── RecyclerView ──────────────────────────────────────────────────────
        adapter = new FoodSearchAdapter(this, foodList, this);
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        apiService = ApiClient.getApiService();

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText().toString().trim();
                if (!query.isEmpty()) {
                    hideKeyboard();
                    performSearch(query);
                }
                return true;
            }
            return false;
        });

        showEmptyState(getString(R.string.empty_search));
    }

    /** Sembunyikan soft keyboard setelah user menekan enter. */
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null)
            imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
    }

    private void performSearch(String query) {
        lastQuery = query;
        if (currentCall != null)
            currentCall.cancel();

        showLoading();

        currentCall = apiService.searchFood(query);
        currentCall.enqueue(new Callback<FoodSearchResponse>() {
            @Override
            public void onResponse(Call<FoodSearchResponse> call, Response<FoodSearchResponse> response) {
                if (call.isCanceled())
                    return;

                if (response.isSuccessful()
                        && response.body() != null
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
                if (call.isCanceled())
                    return;
                showError();
            }
        });
    }

    // ── State Helpers ─────────────────────────────────────────────────────────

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

    // ── Item click → DetailActivity ───────────────────────────────────────────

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
        if (currentCall != null)
            currentCall.cancel();
    }

    private void showPremiumPromoDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_premium_promo);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, 
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        dialog.findViewById(R.id.btn_dismiss).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_upgrade).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
