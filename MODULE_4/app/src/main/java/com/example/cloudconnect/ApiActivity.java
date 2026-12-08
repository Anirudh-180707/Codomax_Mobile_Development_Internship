
package com.example.cloudconnect;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiActivity extends AppCompatActivity {

    private Button buttonFetchData;
    private ProgressBar progressBar;
    private TextView textApiStatus;
    private TextView textApiData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_api);

        buttonFetchData = findViewById(R.id.buttonFetchData);
        progressBar = findViewById(R.id.progressBar);
        textApiStatus = findViewById(R.id.textApiStatus);
        textApiData = findViewById(R.id.textApiData);

        buttonFetchData.setOnClickListener(view -> fetchApiData());
    }

    private void fetchApiData() {

        progressBar.setVisibility(View.VISIBLE);
        buttonFetchData.setEnabled(false);

        textApiStatus.setText("Fetching data...");
        textApiData.setText("");

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        "https://jsonplaceholder.typicode.com/posts"
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    InputStream inputStream = connection.getInputStream();

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(inputStream)
                    );

                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();

                    JSONArray posts = new JSONArray(response.toString());

                    StringBuilder result = new StringBuilder();

                    int limit = Math.min(posts.length(), 10);

                    for (int i = 0; i < limit; i++) {

                        JSONObject post = posts.getJSONObject(i);

                        int userId = post.getInt("userId");
                        int postId = post.getInt("id");
                        String title = post.getString("title");
                        String body = post.getString("body");

                        result.append("Post ID: ")
                                .append(postId)
                                .append("\nUser ID: ")
                                .append(userId)
                                .append("\nTitle: ")
                                .append(title)
                                .append("\n\n")
                                .append(body)
                                .append("\n\n------------------------\n\n");
                    }

                    runOnUiThread(() -> {
                        textApiStatus.setText(
                                "API data fetched successfully!"
                        );
                        textApiData.setText(result.toString());
                    });

                } else {
                    throw new Exception(
                            "Server returned response code: " + responseCode
                    );
                }

            } catch (Exception e) {

                runOnUiThread(() -> {
                    textApiStatus.setText("Failed to fetch API data.");
                    textApiData.setText(e.getMessage());
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    buttonFetchData.setEnabled(true);
                });
            }

        }).start();
    }
}
