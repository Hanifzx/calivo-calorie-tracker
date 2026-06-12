package com.hanif.calivo.network;

import com.hanif.calivo.model.FoodSearchResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface FatSecretApiService {
    /**
     * Search for foods via the Calivo proxy server.
     * GET https://calivo-proxy.onrender.com/api/search?q={query}
     */
    @GET("api/search")
    Call<FoodSearchResponse> searchFood(@Query("q") String query);
}
