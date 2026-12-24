package pk.org.cas.calculater;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CurrencyActivity extends AppCompatActivity {

    private ImageButton btnBack, btnRefresh;
    private Spinner spinnerFrom, spinnerTo;
    private EditText etAmount;
    private TextView tvResult, tvStatus;
    private MaterialButton btnSwap, btnClear, btnConvert;

    private CurrencyRateManager currencyRateManager;
    private Map<String, Double> currentRates;
    private List<String> currencyList = new ArrayList<>();
    private boolean isUpdating = false;
    private boolean isFromCache = false;

    @Override
    protected void attachBaseContext(Context newBase) {
        Configuration config = newBase.getResources().getConfiguration();
        config.fontScale = 1.0f;
        Context context = newBase.createConfigurationContext(config);
        super.attachBaseContext(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency);


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            android.view.WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(android.view.WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }

        currencyRateManager = new CurrencyRateManager(this);

        btnBack = findViewById(R.id.btnBack);
        btnRefresh = findViewById(R.id.btnRefresh);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        etAmount = findViewById(R.id.etAmount);
        tvResult = findViewById(R.id.tvResult);
        tvStatus = findViewById(R.id.tvStatus);
        btnSwap = findViewById(R.id.btnSwap);
        btnClear = findViewById(R.id.btnClear);
        btnConvert = findViewById(R.id.btnConvert);

        btnBack.setOnClickListener(v -> finish());

        btnRefresh.setOnClickListener(v -> {
            Toast.makeText(this, "Refreshing rates...", Toast.LENGTH_SHORT).show();
            fetchRates(true);
        });

        btnClear.setOnClickListener(v -> {
            etAmount.setText("1");
            tvResult.setText("0.00");
        });

        btnSwap.setOnClickListener(v -> {
            int fromPos = spinnerFrom.getSelectedItemPosition();
            int toPos = spinnerTo.getSelectedItemPosition();
            if (currencyList.size() > 1) {
                spinnerFrom.setSelection(toPos);
                spinnerTo.setSelection(fromPos);
                calculateConversion();
            }
        });

        btnConvert.setOnClickListener(v -> {
            calculateConversion();
            Toast.makeText(this, "Converted", Toast.LENGTH_SHORT).show();
        });

        etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isUpdating) {
                    calculateConversion();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        AdapterView.OnItemSelectedListener itemSelectedListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!isUpdating) {
                    calculateConversion();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerFrom.setOnItemSelectedListener(itemSelectedListener);
        spinnerTo.setOnItemSelectedListener(itemSelectedListener);

        fetchRates(false);
    }

    private String getCurrencyDisplayString(String code) {
        if (code == null) return "";
        String flag;
        String name;
        switch (code.toUpperCase()) {
            case "USD": flag = "🇺🇸"; name = "United States"; break;
            case "PKR": flag = "🇵🇰"; name = "Pakistan"; break;
            case "EUR": flag = "🇪🇺"; name = "Europe"; break;
            case "GBP": flag = "🇬🇧"; name = "United Kingdom"; break;
            case "SAR": flag = "🇸🇦"; name = "Saudi Arabia"; break;
            case "AED": flag = "🇦🇪"; name = "UAE"; break;
            case "INR": flag = "🇮🇳"; name = "India"; break;
            case "CAD": flag = "🇨🇦"; name = "Canada"; break;
            case "AUD": flag = "🇦🇺"; name = "Australia"; break;
            case "CNY": flag = "🇨🇳"; name = "China"; break;
            case "JPY": flag = "🇯🇵"; name = "Japan"; break;
            case "TRY": flag = "🇹🇷"; name = "Turkey"; break;
            case "CHF": flag = "🇨🇭"; name = "Switzerland"; break;
            case "NZD": flag = "🇳🇿"; name = "New Zealand"; break;
            case "SGD": flag = "🇸🇬"; name = "Singapore"; break;
            case "HKD": flag = "🇭🇰"; name = "Hong Kong"; break;
            case "ZAR": flag = "🇿🇦"; name = "South Africa"; break;
            case "BRL": flag = "🇧🇷"; name = "Brazil"; break;
            case "MXN": flag = "🇲🇽"; name = "Mexico"; break;
            case "SEK": flag = "🇸🇪"; name = "Sweden"; break;
            case "NOK": flag = "🇳🇴"; name = "Norway"; break;
            case "DKK": flag = "🇩🇰"; name = "Denmark"; break;
            case "PLN": flag = "🇵🇱"; name = "Poland"; break;
            case "THB": flag = "🇹🇭"; name = "Thailand"; break;
            case "IDR": flag = "🇮🇩"; name = "Indonesia"; break;
            case "MYR": flag = "🇲🇾"; name = "Malaysia"; break;
            case "PHP": flag = "🇵🇭"; name = "Philippines"; break;
            case "KRW": flag = "🇰🇷"; name = "South Korea"; break;
            case "TWD": flag = "🇹🇼"; name = "Taiwan"; break;
            case "HUF": flag = "🇭🇺"; name = "Hungary"; break;
            case "CZK": flag = "🇨🇿"; name = "Czech Republic"; break;
            case "ILS": flag = "🇮🇱"; name = "Israel"; break;
            case "CLP": flag = "🇨🇱"; name = "Chile"; break;
            case "RON": flag = "🇷🇴"; name = "Romania"; break;
            case "BGN": flag = "🇧🇬"; name = "Bulgaria"; break;
            case "ARS": flag = "🇦🇷"; name = "Argentina"; break;
            case "COP": flag = "🇨🇴"; name = "Colombia"; break;
            case "PEN": flag = "🇵🇪"; name = "Peru"; break;
            case "EGP": flag = "🇪🇬"; name = "Egypt"; break;
            case "QAR": flag = "🇶🇦"; name = "Qatar"; break;
            case "KWD": flag = "🇰🇼"; name = "Kuwait"; break;
            case "OMR": flag = "🇴🇲"; name = "Oman"; break;
            case "BHD": flag = "🇧🇭"; name = "Bahrain"; break;
            case "JOD": flag = "🇯🇴"; name = "Jordan"; break;
            case "LKR": flag = "🇱🇰"; name = "Sri Lanka"; break;
            case "BDT": flag = "🇧🇩"; name = "Bangladesh"; break;
            case "NPR": flag = "🇳🇵"; name = "Nepal"; break;
            case "KZT": flag = "🇰🇿"; name = "Kazakhstan"; break;
            case "UAH": flag = "🇺🇦"; name = "Ukraine"; break;
            case "VND": flag = "🇻🇳"; name = "Vietnam"; break;
            default: flag = "🏳️"; name = code; break;
        }
        return flag + " " + code.toUpperCase() + " - " + name;
    }

    private void fetchRates(boolean forceRefresh) {
        tvStatus.setText("Fetching exchange rates...");
        currencyRateManager.getRates(forceRefresh, new CurrencyRateManager.RateCallback() {
            @Override
            public void onRatesReady(Map<String, Double> rates, boolean fromCache) {
                currentRates = rates;
                isFromCache = fromCache;
                List<String> rawCodes = new ArrayList<>(rates.keySet());
                Collections.sort(rawCodes);

                currencyList = new ArrayList<>();
                for (String code : rawCodes) {
                    currencyList.add(getCurrencyDisplayString(code));
                }

                isUpdating = true;
                ArrayAdapter<String> adapter = new ArrayAdapter<>(CurrencyActivity.this,
                        android.R.layout.simple_spinner_item, currencyList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                spinnerFrom.setAdapter(adapter);
                spinnerTo.setAdapter(adapter);

                int usdIndex = -1;
                int pkrIndex = -1;
                for (int i = 0; i < currencyList.size(); i++) {
                    String item = currencyList.get(i);
                    if (item.contains("USD")) usdIndex = i;
                    if (item.contains("PKR")) pkrIndex = i;
                }

                if (usdIndex != -1) spinnerFrom.setSelection(usdIndex);
                else if (!currencyList.isEmpty()) spinnerFrom.setSelection(0);

                if (pkrIndex != -1) spinnerTo.setSelection(pkrIndex);
                else if (currencyList.size() > 1) spinnerTo.setSelection(1);
                else if (!currencyList.isEmpty()) spinnerTo.setSelection(0);

                isUpdating = false;

                calculateConversion();
            }

            @Override
            public void onError(String message) {
                tvStatus.setText("Error: " + message);
                Toast.makeText(CurrencyActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getSelectedCode(Spinner spinner) {
        if (spinner.getSelectedItem() == null) return null;
        String selected = spinner.getSelectedItem().toString();
        if (currentRates != null) {
            for (String code : currentRates.keySet()) {
                if (selected.contains(code)) {
                    return code;
                }
            }
        }
        try {
            String[] parts = selected.split(" - ");
            for (String part : parts) {
                String cleaned = part.replaceAll("[^A-Z]", "").trim();
                if (cleaned.length() == 3) {
                    return cleaned;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void calculateConversion() {
        if (currentRates == null || currentRates.isEmpty()) return;
        String fromCode = getSelectedCode(spinnerFrom);
        String toCode = getSelectedCode(spinnerTo);
        if (fromCode == null || toCode == null) return;

        String amountStr = etAmount.getText().toString().trim();
        double amount = 1.0;
        try {
            if (!amountStr.isEmpty()) {
                amount = Double.parseDouble(amountStr);
            }
        } catch (NumberFormatException e) {
            amount = 0.0;
        }

        double result = CurrencyRateManager.convert(amount, fromCode, toCode, currentRates);
        tvResult.setText(String.format("%.2f", result));
        updateStatusText();
    }

    private void updateStatusText() {
        if (currentRates == null || currentRates.isEmpty()) return;
        String fromCode = getSelectedCode(spinnerFrom);
        String toCode = getSelectedCode(spinnerTo);
        if (fromCode == null || toCode == null) return;

        double rate = CurrencyRateManager.convert(1.0, fromCode, toCode, currentRates);
        String cacheStatus = isFromCache ? "Offline cached rate" : "Live rate loaded successfully";
        tvStatus.setText(String.format("1 %s = %.4f %s (%s)", fromCode, rate, toCode, cacheStatus));
    }

    private void convertCurrency() {
        calculateConversion();
    }
}
