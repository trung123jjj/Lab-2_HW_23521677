package com.example.sentimentanalysis;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout mainLayout;
    private EditText inputText;
    private Button btnPredict;
    private TextView emojiText;
    private TextView resultText;
    private ProgressBar progressBar;

    private final OkHttpClient client = new OkHttpClient();
    // Sử dụng IP thực tế từ Terminal của bạn để kết nối ổn định hơn
    private static final String API_URL = "http://192.168.1.13:5000/predict";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        mainLayout = findViewById(R.id.mainLayout);
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputText = findViewById(R.id.inputText);
        btnPredict = findViewById(R.id.btnPredict);
        emojiText = findViewById(R.id.emojiText);
        resultText = findViewById(R.id.resultText);
        progressBar = findViewById(R.id.progressBar);

        btnPredict.setOnClickListener(v -> predictSentiment());
    }

    private void predictSentiment() {
        String text = inputText.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập văn bản", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        resultText.setText("Đang phân tích...");

        new Thread(() -> {
            try {
                JsonObject json = new JsonObject();
                json.addProperty("text", text);

                RequestBody body = RequestBody.create(
                        json.toString(),
                        MediaType.parse("application/json; charset=utf-8")
                );

                Request request = new Request.Builder()
                        .url(API_URL)
                        .post(body)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String responseBody = response.body().string();
                        runOnUiThread(() -> handleResponse(responseBody));
                    } else {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            resultText.setText("");
                            Toast.makeText(MainActivity.this,
                                    "Lỗi server: " + response.code(), Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            } catch (IOException e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    resultText.setText("");
                    Toast.makeText(MainActivity.this,
                            "Lỗi kết nối: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void handleResponse(String responseBody) {
        progressBar.setVisibility(View.GONE);
        try {
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            
            // Lấy nhãn từ mô hình (POS, NEG, NEU)
            String sentiment = json.get("sentiment").getAsString().toUpperCase();

            String emoji;
            int bgColor;

            // Logic chỉ có 2 trạng thái: Buồn (NEG) và Vui (Các trường hợp còn lại)
            if (sentiment.contains("NEG")) {
                emoji = "☹️"; // Mặt buồn
                bgColor = Color.parseColor("#8B0000"); // Đỏ đậm
                sentiment = "NEGATIVE";
            } else {
                emoji = "😃"; // Mặt vui
                bgColor = Color.parseColor("#2E7D32"); // Xanh lá
                sentiment = "POSITIVE";
            }

            mainLayout.setBackgroundColor(bgColor);
            emojiText.setText(emoji);
            resultText.setText(sentiment);
            
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi xử lý kết quả: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
