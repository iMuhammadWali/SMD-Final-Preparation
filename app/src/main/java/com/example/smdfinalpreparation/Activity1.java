package com.example.smdfinalpreparation;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


// TODO: Explicit intent, send parameters
// TODO: StartActivityForResult()
// After that, permissions
// After that, List View
// Fragments as well
// After that dialog boxes.
// After that shared preferences
// After that, RecyclerView
// After that, SQLite
public class Activity1 extends AppCompatActivity {

    Button btnOpenCamera, btnMove;
    ImageView ivPhoto;
    ActivityResultLauncher<Intent> cameraLauncher;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_1);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnOpenCamera = findViewById(R.id.btnOpenCamera);
        btnMove = findViewById(R.id.btnMove);
        ivPhoto = findViewById(R.id.ivPhoto);
        cameraLauncher = registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        result ->{
                            if (result.getResultCode() == RESULT_OK && result.getData() != null){
                                Bitmap bits = (Bitmap) result.getData().getExtras().get("data");
                                ivPhoto.setImageBitmap(bits);
                            }
                        }
                );

        btnOpenCamera.setOnClickListener(v->{
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED){
//            Toast.makeText(this, "Why is this not working", Toast.LENGTH_SHORT).show();
                openCamera();
            }
            else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 101);
            }
        });
        btnMove.setOnClickListener(v->{
            startActivity(new Intent(this, Activity2.class));
        });
    }

    private void openCamera() {
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(i);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);

        if (requestCode == 101){
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                openCamera();
            }
        }
    }
}