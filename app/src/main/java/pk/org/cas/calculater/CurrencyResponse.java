package pk.org.cas.calculater;

import com.google.gson.annotations.SerializedName;

import java.util.Map;

public class CurrencyResponse {
    @SerializedName("date")
    public String date;

    @SerializedName("base")
    public String base;

    @SerializedName("quote")
    public String quote;

    @SerializedName("rate")
    public double rate;
}
