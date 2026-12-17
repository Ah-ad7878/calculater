package pk.org.cas.calculater;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiServices {
    @GET("v2/rates")
    Call<List<CurrencyResponse>> getRates(@Query("base") String baseCurrency);
}