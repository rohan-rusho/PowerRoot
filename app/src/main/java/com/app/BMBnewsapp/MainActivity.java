package com.app.BMBnewsapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputNumberPowerRoot, inputExpRoot;
    private RadioGroup radioGroupMode;
    private RadioButton rbExponent, rbRoot;
    private CheckBox chkScientific;
    private Button btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult, textInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        inputNumberPowerRoot = findViewById(R.id.inputNumberPowerRoot);
        inputExpRoot = findViewById(R.id.inputExpRoot);
        radioGroupMode = findViewById(R.id.radioGroupMode);
        rbExponent = findViewById(R.id.rbExponent);
        rbRoot = findViewById(R.id.rbRoot);
        chkScientific = findViewById(R.id.chkScientific);
        btnCalculate = findViewById(R.id.btnCalculatePowerRoot);
        btnCopy = findViewById(R.id.btnCopyPowerRoot);
        btnShare = findViewById(R.id.btnSharePowerRoot);
        btnReset = findViewById(R.id.btnResetPowerRoot);
        resultCard = findViewById(R.id.resultCardPowerRoot);
        textResult = findViewById(R.id.textResultPowerRoot);
        textInfo = findViewById(R.id.textInfoPowerRoot);

        btnCalculate.setOnClickListener(v -> calculate());

        btnReset.setOnClickListener(v -> {
            inputNumberPowerRoot.setText("");
            inputExpRoot.setText("");
            resultCard.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });

        btnCopy.setOnClickListener(v -> {
            String text = textResult.getText().toString() + "\n" + textInfo.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("PowerRoot Result", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String text = textResult.getText().toString() + "\n" + textInfo.getText().toString();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private void calculate() {
        String baseStr = inputNumberPowerRoot.getText().toString().trim();
        String expStr = inputExpRoot.getText().toString().trim();

        if (TextUtils.isEmpty(baseStr)) {
            inputNumberPowerRoot.setError("Enter base number");
            return;
        }
        if (TextUtils.isEmpty(expStr)) {
            inputExpRoot.setError("Enter exponent/root value");
            return;
        }

        double base;
        double expVal;
        try {
            base = Double.parseDouble(baseStr);
        } catch (NumberFormatException e) {
            inputNumberPowerRoot.setError("Invalid number");
            return;
        }
        try {
            expVal = Double.parseDouble(expStr);
        } catch (NumberFormatException e) {
            inputExpRoot.setError("Invalid exponent/root");
            return;
        }

        boolean isRoot = rbRoot.isChecked();
        // For root we expect an integer n (n-th root). We'll accept decimals but validate.
        double result;
        String detail;

        if (!isRoot) {
            // Exponent mode: base ^ expVal
            result = Math.pow(base, expVal);
            detail = formatDetail(base, expVal, false);
        } else {
            // Root mode: n-th root. expVal should be non-zero.
            if (expVal == 0) {
                inputExpRoot.setError("Root order cannot be zero");
                return;
            }
            // If base is negative and root order is even -> invalid (complex)
            double n = expVal;
            // decide if expVal is integer (within small epsilon)
            boolean nIsInteger = Math.abs(Math.round(n) - n) < 1e-9;
            int nInt = (int) Math.round(n);
            if (base < 0 && nIsInteger && (nInt % 2 == 0)) {
                inputNumberPowerRoot.setError("Even root of negative number is not real");
                return;
            }
            // compute root using Math.pow
            if (base < 0 && nIsInteger) {
                // odd integer root: preserve negative sign
                result = -Math.pow(Math.abs(base), 1.0 / nInt);
            } else if (base < 0 && !nIsInteger) {
                // negative base with non-integer root -> complex
                inputNumberPowerRoot.setError("Non-integer root of negative number is not real");
                return;
            } else {
                result = Math.pow(base, 1.0 / n);
            }
            detail = formatDetail(base, n, true);
        }

        boolean scientific = chkScientific.isChecked();
        String formatted = formatResult(result, scientific);

        textResult.setText("Result: " + formatted);
        textInfo.setText(detail);
        resultCard.setVisibility(View.VISIBLE);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private String formatDetail(double base, double exp, boolean rootMode) {
        if (!rootMode) {
            return "Computed: " + base + " ^ " + exp;
        } else {
            boolean isInt = Math.abs(Math.round(exp) - exp) < 1e-9;
            if (isInt) {
                return "Computed: " + " " + getOrdinal((int)Math.round(exp)) + " root of " + base;
            } else {
                return "Computed: " + " " + exp + "th root of " + base;
            }
        }
    }

    private String formatResult(double value, boolean scientific) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return String.valueOf(value);
        }
        // use DecimalFormat for normal and scientific representations
        if (scientific) {
            DecimalFormat sci = new DecimalFormat("0.######E0");
            return sci.format(value);
        } else {
            // normal formatting: up to 8 decimal places, remove trailing zeros
            DecimalFormat norm = new DecimalFormat("#.########");
            return norm.format(value);
        }
    }

    private String getOrdinal(int n) {
        if (n <= 0) return n + "th";
        int mod100 = n % 100;
        if (mod100 >= 11 && mod100 <= 13) return n + "th";
        switch (n % 10) {
            case 1: return n + "st";
            case 2: return n + "nd";
            case 3: return n + "rd";
            default: return n + "th";
        }
    }
}