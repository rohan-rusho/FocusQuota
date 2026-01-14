package com.studio.sps_photography;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextAvailableEnergy, editTextTaskLoad;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textFocusQuotaResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextAvailableEnergy = findViewById(R.id.editTextAvailableEnergy);
        editTextTaskLoad = findViewById(R.id.editTextTaskLoad);
        btnCalculate = findViewById(R.id.btnCalculateFocusQuota);
        btnCopy = findViewById(R.id.btnCopyFocusQuota);
        btnShare = findViewById(R.id.btnShareFocusQuota);
        btnReset = findViewById(R.id.btnResetFocusQuota);
        resultCard = findViewById(R.id.resultCardFocusQuota);
        textFocusQuotaResult = findViewById(R.id.textFocusQuotaResult);

        resultCard.setVisibility(View.VISIBLE);
        textFocusQuotaResult.setText("Max focus minutes will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateFocusQuota());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    /**
     * Calculation logic:
     * - If task load is 0, max focus minutes = available energy * 1.5 (arbitrary good session value)
     * - Else, max focus minutes = max(0, available energy * 1.5 - task load * 8)
     * (1.5 and 8 are reasonable scale factors for energy-effort. Tweak as desired.)
     */
    private void calculateFocusQuota() {
        String energyStr = editTextAvailableEnergy.getText().toString().trim();
        String loadStr = editTextTaskLoad.getText().toString().trim();

        if (energyStr.isEmpty() || loadStr.isEmpty()) {
            Toast.makeText(this, "Enter both energy and task load.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int energy = Integer.parseInt(energyStr);
            int load = Integer.parseInt(loadStr);

            if (energy < 0 || energy > 100) {
                resultText = "Energy must be between 0 and 100.";
            } else if (load < 0) {
                resultText = "Task load cannot be negative.";
            } else {
                int minutes;
                if (load == 0) {
                    minutes = Math.round(energy * 1.5f);
                } else {
                    minutes = Math.round(energy * 1.5f - load * 8f);
                }
                if (minutes < 0) minutes = 0;
                resultText = "Max Focus Minutes: " + minutes;
            }

            textFocusQuotaResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Max Focus Minutes:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Max Focus Minutes:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textFocusQuotaResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Max Focus Minutes:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FocusQuota Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Max Focus Minutes:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextAvailableEnergy.setText("");
        editTextTaskLoad.setText("");
        resultText = "";
        textFocusQuotaResult.setText("Max focus minutes will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}