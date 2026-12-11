package dev.arina.drawboard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

public class DrawingView extends View {

    private final ArrayList<DrawingItem> items =
            new ArrayList<>();

    private final ArrayList<DrawingItem> redoItems =
            new ArrayList<>();

    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private DrawingItem currentItem;

    private DrawingTool currentTool = DrawingTool.PEN;

    private int currentColor = Color.BLACK;

    private float strokeWidth = 6f;

    private String currentText = "";

    private final int backgroundColor =
            Color.rgb(248, 249, 250);

    public DrawingView(Context context) {
        super(context);
        init();
    }

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DrawingView(Context context,
                       AttributeSet attrs,
                       int defStyleAttr) {

        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        setBackgroundColor(backgroundColor);
    }

    // =========================
    // TOOL SETTINGS
    // =========================

    public void setTool(DrawingTool tool) {
        currentTool = tool;
    }

    public void setColor(int color) {
        currentColor = color;
    }

    public void setStrokeWidth(float width) {
        strokeWidth = width;
    }

    public void setDrawingText(String text) {
        currentText = text;
    }

    // =========================
    // DRAWING
    // =========================

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        for (DrawingItem item : items) {
            drawItem(canvas, item);
        }

        if (currentItem != null) {
            drawItem(canvas, currentItem);
        }
    }

    private void drawItem(Canvas canvas, DrawingItem item) {

        paint.setColor(item.color);
        paint.setStrokeWidth(item.strokeWidth);
        paint.setStyle(Paint.Style.STROKE);

        switch (item.tool) {

            case PEN:

                canvas.drawPath(item.path, paint);

                break;

            case ERASER:

                paint.setColor(backgroundColor);

                canvas.drawPath(item.path, paint);

                break;

            case LINE:

                canvas.drawLine(
                        item.startX,
                        item.startY,
                        item.endX,
                        item.endY,
                        paint
                );

                break;

            case RECTANGLE:

                canvas.drawRect(
                        getBounds(item),
                        paint
                );

                break;

            case CIRCLE:

                canvas.drawOval(
                        getBounds(item),
                        paint
                );

                break;

            case ARROW:

                drawArrow(canvas, item);

                break;

            case TEXT:

                paint.setStyle(Paint.Style.FILL);

                paint.setTextSize(
                        Math.max(32f, item.strokeWidth * 6)
                );

                canvas.drawText(
                        item.text,
                        item.startX,
                        item.startY,
                        paint
                );

                break;
        }
    }

    private RectF getBounds(DrawingItem item) {

        return new RectF(
                Math.min(item.startX, item.endX),
                Math.min(item.startY, item.endY),
                Math.max(item.startX, item.endX),
                Math.max(item.startY, item.endY)
        );
    }

    private void drawArrow(Canvas canvas, DrawingItem item) {

        canvas.drawLine(
                item.startX,
                item.startY,
                item.endX,
                item.endY,
                paint
        );

        double angle = Math.atan2(
                item.endY - item.startY,
                item.endX - item.startX
        );

        float arrowSize = Math.max(
                30f,
                item.strokeWidth * 4
        );

        float x1 = (float) (
                item.endX -
                        arrowSize * Math.cos(angle - Math.PI / 6)
        );

        float y1 = (float) (
                item.endY -
                        arrowSize * Math.sin(angle - Math.PI / 6)
        );

        float x2 = (float) (
                item.endX -
                        arrowSize * Math.cos(angle + Math.PI / 6)
        );

        float y2 = (float) (
                item.endY -
                        arrowSize * Math.sin(angle + Math.PI / 6)
        );

        canvas.drawLine(
                item.endX,
                item.endY,
                x1,
                y1,
                paint
        );

        canvas.drawLine(
                item.endX,
                item.endY,
                x2,
                y2,
                paint
        );
    }

    // =========================
    // TOUCH EVENTS
    // =========================

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float x = event.getX();
        float y = event.getY();

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                startDrawing(x, y);

                invalidate();

                return true;

            case MotionEvent.ACTION_MOVE:

                updateDrawing(x, y);

                invalidate();

                return true;

            case MotionEvent.ACTION_UP:

                updateDrawing(x, y);

                finishDrawing();

                performClick();

                invalidate();

                return true;

            case MotionEvent.ACTION_CANCEL:

                currentItem = null;

                invalidate();

                return true;
        }

        return super.onTouchEvent(event);
    }

    private void startDrawing(float x, float y) {

        float width = strokeWidth;

        if (currentTool == DrawingTool.ERASER) {
            width = strokeWidth * 5;
        }

        currentItem = new DrawingItem(
                currentTool,
                currentColor,
                width
        );

        currentItem.startX = x;
        currentItem.startY = y;

        currentItem.endX = x;
        currentItem.endY = y;

        if (currentTool == DrawingTool.PEN ||
                currentTool == DrawingTool.ERASER) {

            currentItem.path.moveTo(x, y);

            currentItem.path.lineTo(x + 0.1f, y);
        }

        if (currentTool == DrawingTool.TEXT) {

            currentItem.text = currentText;
        }
    }

    private void updateDrawing(float x, float y) {

        if (currentItem == null) {
            return;
        }

        currentItem.endX = x;
        currentItem.endY = y;

        if (currentItem.tool == DrawingTool.PEN ||
                currentItem.tool == DrawingTool.ERASER) {

            currentItem.path.lineTo(x, y);
        }
    }

    private void finishDrawing() {

        if (currentItem == null) {
            return;
        }

        if (currentItem.tool != DrawingTool.TEXT ||
                !currentItem.text.trim().isEmpty()) {

            items.add(currentItem);

            redoItems.clear();
        }

        currentItem = null;
    }

    @Override
    public boolean performClick() {

        super.performClick();

        return true;
    }

    // =========================
    // UNDO / REDO
    // =========================

    public void undo() {

        if (!items.isEmpty()) {

            DrawingItem item =
                    items.remove(items.size() - 1);

            redoItems.add(item);

            invalidate();
        }
    }

    public void redo() {

        if (!redoItems.isEmpty()) {

            DrawingItem item =
                    redoItems.remove(redoItems.size() - 1);

            items.add(item);

            invalidate();
        }
    }

    // =========================
    // CLEAR
    // =========================

    public void clearCanvas() {

        items.clear();

        redoItems.clear();

        currentItem = null;

        invalidate();
    }

    // =========================
    // EXPORT
    // =========================

    public Bitmap getBitmap() {

        Bitmap bitmap = Bitmap.createBitmap(
                getWidth(),
                getHeight(),
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);

        canvas.drawColor(backgroundColor);

        for (DrawingItem item : items) {
            drawItem(canvas, item);
        }

        return bitmap;
    }
}