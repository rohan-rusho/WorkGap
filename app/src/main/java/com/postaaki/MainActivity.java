package com.postaaki;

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
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextStartTime, editTextEndTime;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textWorkGapResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextStartTime = findViewById(R.id.editTextStartTime);
        editTextEndTime = findViewById(R.id.editTextEndTime);
        btnCalculate = findViewById(R.id.btnCalculateWorkGap);
        btnCopy = findViewById(R.id.btnCopyWorkGap);
        btnShare = findViewById(R.id.btnShareWorkGap);
        btnReset = findViewById(R.id.btnResetWorkGap);
        resultCard = findViewById(R.id.resultCardWorkGap);
        textWorkGapResult = findViewById(R.id.textWorkGapResult);

        resultCard.setVisibility(View.VISIBLE);
        textWorkGapResult.setText("Work duration will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWorkGap();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWorkGap() {
        String startStr = editTextStartTime.getText().toString().trim();
        String endStr = editTextEndTime.getText().toString().trim();

        if (startStr.isEmpty() || endStr.isEmpty()) {
            Toast.makeText(this, "Enter both start and end times.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);

        try {
            Date start = sdf.parse(startStr);
            Date end = sdf.parse(endStr);

            if (start == null || end == null) throw new ParseException("", 0);

            long startMillis = start.getTime();
            long endMillis = end.getTime();

            if (endMillis <= startMillis)
                endMillis += 24 * 60 * 60 * 1000; // handles overnight

            long diffMillis = endMillis - startMillis;
            long hours = diffMillis / (60 * 60 * 1000);
            long minutes = (diffMillis / (60 * 1000)) % 60;

            resultText = "Work duration: " + hours + "h " + minutes + "m";
            textWorkGapResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (ParseException e) {
            Toast.makeText(this, "Time format must be HH:mm (e.g. 08:30)", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WorkGap Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextStartTime.setText("");
        editTextEndTime.setText("");
        resultText = "";
        textWorkGapResult.setText("Work duration will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}