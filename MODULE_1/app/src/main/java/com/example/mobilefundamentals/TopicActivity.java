
package com.example.mobilefundamentals;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TopicActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topic);

        TextView topicTitle = findViewById(R.id.topicTitle);
        TextView topicDescription = findViewById(R.id.topicDescription);
        Button btnBack = findViewById(R.id.btnBack);

        String title = getIntent().getStringExtra("topicTitle");
        String description = getIntent().getStringExtra("topicDescription");

        if (title != null) {
            topicTitle.setText(title);
        }

        if (description != null) {
            topicDescription.setText(description);
        }

        btnBack.setOnClickListener(v -> finish());
    }
}
