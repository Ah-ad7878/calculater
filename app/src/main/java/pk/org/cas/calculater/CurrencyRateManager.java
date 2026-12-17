package pk.org.cas.calculater;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CurrencyRateManager {

    private static final String BASE_URL = "https://api.frankfurter.dev/";
    private static final String PREF_NAME = "currency_rates_pref";
    private static final String KEY_RATES_JSON = "rates_json";
    private static final String KEY_LAST_FETCH = "last_fetch_time";
    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000L;

    public interface RateCallback {
        void onRatesReady(Map<String, Double> rates, boolean fromCache);
        void onError(String message);
    }

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final ApiServices apiService;

    public CurrencyRateManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.apiService = retrofit.create(ApiServices.class);
    }

    public void getRates(boolean forceRefresh, RateCallback callback) {
        long lastFetch = prefs.getLong(KEY_LAST_FETCH, 0);
        long now = System.currentTimeMillis();
        Map<String, Double> cachedRates = loadCachedRates();

        if (!forceRefresh && !cachedRates.isEmpty() && (now - lastFetch) < ONE_DAY_MS) {
            callback.onRatesReady(cachedRates, true);
            return;
        }

        apiService.getRates("USD").enqueue(new Callback<List<CurrencyResponse>>() {
            @Override
            public void onResponse(Call<List<CurrencyResponse>> call, Response<List<CurrencyResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Map<String, Double> rates = new HashMap<>();
                    rates.put("USD", 1.0); // Base currency

                    for (CurrencyResponse item : response.body()) {
                        if (item.quote != null) {
                            rates.put(item.quote, item.rate);
                        }
                    }

                    saveRatesToCache(rates, now);
                    callback.onRatesReady(rates, false);
                } else {
                    handleFallback(cachedRates, callback, "API response failed");
                }
            }

            @Override
            public void onFailure(Call<List<CurrencyResponse>> call, Throwable t) {
                handleFallback(cachedRates, callback, "No internet connection");
            }
        });
    }

    private void handleFallback(Map<String, Double> cachedRates, RateCallback callback, String error) {
        if (!cachedRates.isEmpty()) {
            callback.onRatesReady(cachedRates, true);
        } else {
            callback.onError(error);
        }
    }

    private void saveRatesToCache(Map<String, Double> rates, long timestamp) {
        String json = gson.toJson(rates);
        prefs.edit()
                .putString(KEY_RATES_JSON, json)
                .putLong(KEY_LAST_FETCH, timestamp)
                .apply();
    }

    private Map<String, Double> loadCachedRates() {
        String json = prefs.getString(KEY_RATES_JSON, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, Double>>() {}.getType();
        Map<String, Double> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public static double convert(double amount, String fromCode, String toCode, Map<String, Double> rates) {
        if (rates == null || !rates.containsKey(fromCode) || !rates.containsKey(toCode)) {
            return 0.0;
        }
        Double fromRate = rates.get(fromCode);
        Double toRate = rates.get(toCode);
        if (fromRate == null || toRate == null || fromRate == 0.0) {
            return 0.0;
        }
        return (amount / fromRate) * toRate;
    }
}
