
package com.example.campusbite;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class ImageActivity extends AppCompatActivity {

    private ImageView imagePreview;

    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<Void> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image);

        imagePreview = findViewById(R.id.imagePreview);

        Button buttonGallery = findViewById(R.id.buttonGallery);
        Button buttonTakePhoto = findViewById(R.id.buttonTakePhoto);
        Button buttonBack = findViewById(R.id.buttonBack);

        // Gallery launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imagePreview.setImageURI(uri);

                        Toast.makeText(
                                this,
                                "Image selected successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        // Camera launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {
                    if (bitmap != null) {
                        imagePreview.setImageBitmap(bitmap);

                        Toast.makeText(
                                this,
                                "Photo captured successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    } else {
                        Toast.makeText(
                                this,
                                "Camera capture cancelled",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        // Open gallery
        buttonGallery.setOnClickListener(v ->
                galleryLauncher.launch("image/*")
        );

        // Open camera
        buttonTakePhoto.setOnClickListener(v ->
                cameraLauncher.launch(null)
        );

        // Return to home screen
        buttonBack.setOnClickListener(v -> finish());
    }
}
