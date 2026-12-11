package dev.arina.drawboard;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Toast;
import android.graphics.drawable.GradientDrawable;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.OutputStream;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity {

    private DrawingView drawingView;

    private Button[] toolButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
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

        drawingView = findViewById(R.id.drawingView);

        setupTools();
        setupColors();
        setupActions();
        setupStrokeWidth();
    }

    private void setupTools() {

        toolButtons = new Button[]{

                findViewById(R.id.btnPen),
                findViewById(R.id.btnEraser),
                findViewById(R.id.btnLine),
                findViewById(R.id.btnArrow),
                findViewById(R.id.btnRectangle),
                findViewById(R.id.btnCircle),
                findViewById(R.id.btnText)
        };

        DrawingTool[] tools = {

                DrawingTool.PEN,
                DrawingTool.ERASER,
                DrawingTool.LINE,
                DrawingTool.ARROW,
                DrawingTool.RECTANGLE,
                DrawingTool.CIRCLE,
                DrawingTool.TEXT
        };

        for (int i = 0; i < toolButtons.length; i++) {

            final int index = i;

            toolButtons[i].setOnClickListener(v -> {

                if (tools[index] == DrawingTool.TEXT) {

                    showTextDialog();

                } else {

                    selectTool(index, tools[index]);
                }
            });
        }

        selectTool(0, DrawingTool.PEN);
    }

    private void selectTool(int index, DrawingTool tool) {

        drawingView.setTool(tool);

        for (Button button : toolButtons) {

            button.setBackgroundTintList(null);
            button.setBackgroundColor(Color.TRANSPARENT);
            button.setTextColor(Color.BLACK);
        }

        toolButtons[index].setBackgroundResource(
                R.drawable.bg_selected_tool
        );

        toolButtons[index].setTextColor(Color.WHITE);
    }

    private void setupColors() {

        setColorButton(R.id.colorBlack, R.color.black);
        setColorButton(R.id.colorRed, R.color.draw_red);
        setColorButton(R.id.colorBlue, R.color.draw_blue);
        setColorButton(R.id.colorGreen, R.color.draw_green);
        setColorButton(R.id.colorYellow, R.color.draw_yellow);
        setColorButton(R.id.colorPurple, R.color.draw_purple);
    }

    private void setColorButton(int buttonId, int colorId) {

        Button button = findViewById(buttonId);

        int color = getColor(colorId);

        button.setBackgroundTintList(null);

        GradientDrawable background = new GradientDrawable();

        background.setShape(GradientDrawable.OVAL);
        background.setColor(color);

        button.setBackground(background);

        button.setOnClickListener(v -> {

            drawingView.setColor(color);
        });
    }
    private void saveDrawing() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {

            Toast.makeText(
                    this,
                    "Saving requires Android 10 or newer",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Get the drawing on the UI thread
        Bitmap bitmap = drawingView.getBitmap();

        // Save the image on a background thread
        new Thread(() -> {

            String fileName = "DrawBoard_" +
                    System.currentTimeMillis() + ".png";

            ContentValues values = new ContentValues();

            values.put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    fileName
            );

            values.put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/png"
            );

            values.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/DrawBoard"
            );

            values.put(
                    MediaStore.Images.Media.IS_PENDING,
                    1
            );

            Uri uri = null;

            try {

                uri = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        values
                );

                if (uri == null) {
                    throw new Exception("Cannot create image");
                }

                try (OutputStream stream =
                             getContentResolver().openOutputStream(uri)) {

                    if (stream == null ||
                            !bitmap.compress(
                                    Bitmap.CompressFormat.PNG,
                                    100,
                                    stream
                            )) {

                        throw new Exception("Cannot save image");
                    }
                }

                values.clear();

                values.put(
                        MediaStore.Images.Media.IS_PENDING,
                        0
                );

                getContentResolver().update(
                        uri,
                        values,
                        null,
                        null
                );
                DrawingEntity drawing = new DrawingEntity(
                        fileName,
                        uri.toString(),
                        System.currentTimeMillis()
                );

                AppDatabase.getInstance(getApplicationContext())
                        .drawingDao()
                        .insert(drawing);
                runOnUiThread(() -> {

                    Toast.makeText(
                            MainActivity.this,
                            "Drawing saved to Gallery!",
                            Toast.LENGTH_SHORT
                    ).show();
                });

            } catch (Exception e) {

                if (uri != null) {
                    getContentResolver().delete(
                            uri,
                            null,
                            null
                    );
                }

                runOnUiThread(() -> {

                    Toast.makeText(
                            MainActivity.this,
                            "Error saving drawing",
                            Toast.LENGTH_SHORT
                    ).show();
                });

            } finally {

                bitmap.recycle();
            }

        }).start();
    }
    private void setupActions() {

        findViewById(R.id.btnUndo).setOnClickListener(v -> {

            drawingView.undo();
        });

        findViewById(R.id.btnRedo).setOnClickListener(v -> {

            drawingView.redo();
        });
        findViewById(R.id.btnGallery).setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    GalleryActivity.class
            );

            startActivity(intent);
        });
        findViewById(R.id.btnClear).setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Clear canvas?")
                    .setMessage("Delete the entire drawing?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Clear", (dialog, which) -> {

                        drawingView.clearCanvas();
                    })
                    .show();
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            saveDrawing();
        });
    }

    private void setupStrokeWidth() {

        SeekBar seekBar = findViewById(R.id.seekStroke);

        drawingView.setStrokeWidth(seekBar.getProgress() + 2f);

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        drawingView.setStrokeWidth(progress + 2f);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
    }

    private void showTextDialog() {

        EditText input = new EditText(this);

        input.setHint("Enter your text");
        input.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("Add text")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {

                    String text = input.getText()
                            .toString().trim();

                    if (!text.isEmpty()) {

                        drawingView.setDrawingText(text);

                        selectTool(6, DrawingTool.TEXT);

                        Toast.makeText(
                                this,
                                "Tap the canvas to place text",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }
}