package dev.arina.drawboard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private AppDatabase database;

    private GalleryAdapter adapter;

    private TextView tvDrawingCount;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_gallery);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.galleryRoot),
                (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    int padding = (int) (
                            16 * getResources()
                                    .getDisplayMetrics().density
                    );

                    v.setPadding(
                            bars.left + padding,
                            bars.top + padding,
                            bars.right + padding,
                            bars.bottom + padding
                    );

                    return insets;
                }
        );

        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.setAppearanceLightStatusBars(true);
        controller.setAppearanceLightNavigationBars(true);

        database = AppDatabase.getInstance(this);

        tvDrawingCount = findViewById(
                R.id.tvDrawingCount
        );

        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView recyclerView =
                findViewById(R.id.rvDrawings);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new GalleryAdapter(
                new GalleryAdapter.OnDrawingListener() {

                    @Override
                    public void onOpen(DrawingEntity drawing) {

                        openDrawing(drawing);
                    }

                    @Override
                    public void onDelete(DrawingEntity drawing) {

                        confirmDelete(drawing);
                    }
                }
        );

        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        findViewById(R.id.btnNewDrawing)
                .setOnClickListener(v -> finish());

        loadDrawings();
    }

    private void loadDrawings() {

        new Thread(() -> {

            List<DrawingEntity> drawings =
                    database.drawingDao().getAll();

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                adapter.setDrawings(drawings);

                tvDrawingCount.setText(
                        drawings.size() + " saved drawings"
                );

                tvEmpty.setVisibility(
                        drawings.isEmpty()
                                ? View.VISIBLE
                                : View.GONE
                );
            });

        }).start();
    }

    private void openDrawing(DrawingEntity drawing) {

        Intent intent = new Intent(Intent.ACTION_VIEW);

        intent.setDataAndType(
                Uri.parse(drawing.imageUri),
                "image/png"
        );

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        try {

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Cannot open drawing",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void confirmDelete(DrawingEntity drawing) {

        new AlertDialog.Builder(this)
                .setTitle("Remove drawing?")
                .setMessage(
                        "Remove this drawing from DrawBoard history? " +
                                "The PNG will remain in your phone's gallery."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (dialog, which) -> {

                    deleteDrawing(drawing);
                })
                .show();
    }

    private void deleteDrawing(DrawingEntity drawing) {

        new Thread(() -> {

            database.drawingDao().delete(drawing);

            loadDrawings();

        }).start();
    }
}