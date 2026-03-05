package com.example.zakatcalculater;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.zakatcalculater.databinding.ActivityMainBinding;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    // --- Static Prices in PKR ---
    private static final double GOLD_PRICE_PER_GRAM_PKR = 48804.12;
    private static final double SILVER_PRICE_PER_GRAM_PKR = 764.66;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fetchHijriDate();

        binding.btnCalculate.setOnClickListener(v -> calculateZakat());
    }

    private void fetchHijriDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String todayDate = sdf.format(new Date());
        String url = "https://api.aladhan.com/v1/gToH?date=" + todayDate;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject data = response.getJSONObject("data");
                        JSONObject hijri = data.getJSONObject("hijri");
                        
                        String day = hijri.getString("day");
                        String year = hijri.getString("year");
                        JSONObject month = hijri.getJSONObject("month");
                        
                        String monthName = month.optString("en");
                        if (monthName == null || monthName.isEmpty()) {
                            int monthNumber = month.getInt("number");
                            monthName = getHijriMonthName(monthNumber);
                        }

                        // Final output format: day + space + monthName + space + year
                        String formattedDate = day + " " + monthName + " " + year;
                        binding.tvHijriDate.setText(formattedDate);
                        binding.tvHijriDate.setVisibility(View.VISIBLE);
                    } catch (JSONException e) {
                        binding.tvHijriDate.setVisibility(View.GONE);
                    }
                },
                error -> binding.tvHijriDate.setVisibility(View.GONE)
        );

        queue.add(jsonObjectRequest);
    }

    private String getHijriMonthName(int number) {
        switch (number) {
            case 1: return "Muharram";
            case 2: return "Safar";
            case 3: return "Rabi al-Awwal";
            case 4: return "Rabi al-Thani";
            case 5: return "Jumada al-Awwal";
            case 6: return "Jumada al-Thani";
            case 7: return "Rajab";
            case 8: return "Sha'ban";
            case 9: return "Ramadan";
            case 10: return "Shawwal";
            case 11: return "Dhu al-Qadah";
            case 12: return "Dhu al-Hijjah";
            default: return "";
        }
    }

    private void calculateZakat() {
        try {
            double cash = getTextAsDouble(binding.etCashInHand);
            double bankBalance = getTextAsDouble(binding.etBankBalance);
            double goldGrams = getTextAsDouble(binding.etGold);
            double silverGrams = getTextAsDouble(binding.etSilver);
            double businessAssets = getTextAsDouble(binding.etBusinessAssets);
            double investments = getTextAsDouble(binding.etInvestments);
            double loans = getTextAsDouble(binding.etLoans);

            double goldValue = goldGrams * GOLD_PRICE_PER_GRAM_PKR;
            double silverValue = silverGrams * SILVER_PRICE_PER_GRAM_PKR;

            double totalWealth = (cash + bankBalance + goldValue + silverValue + businessAssets + investments) - loans;

            boolean isGoldNisab = binding.rgNisab.getCheckedRadioButtonId() == R.id.rbGoldNisab;
            double nisabValue;
            if (isGoldNisab) {
                nisabValue = 85 * GOLD_PRICE_PER_GRAM_PKR;
                binding.tvNisabValue.setText(String.format(Locale.US, "Nisab (Gold 85g): Rs. %.2f", nisabValue));
            } else {
                nisabValue = 595 * SILVER_PRICE_PER_GRAM_PKR;
                binding.tvNisabValue.setText(String.format(Locale.US, "Nisab (Silver 595g): Rs. %.2f", nisabValue));
            }

            binding.tvTotalWealth.setText(String.format(Locale.US, "Total Wealth: Rs. %.2f", totalWealth));

            if (totalWealth >= nisabValue) {
                double zakatAmount = totalWealth * 0.025;
                binding.tvZakatAmount.setText(String.format(Locale.US, "Zakat Due: Rs. %.2f", zakatAmount));
                binding.tvZakatAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                binding.tvZakatAmount.setText("Zakat is not obligatory");
                binding.tvZakatAmount.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private double getTextAsDouble(com.google.android.material.textfield.TextInputEditText editText) {
        String text = editText.getText().toString().trim();
        if (text.isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(text);
    }
}
