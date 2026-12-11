package dev.arina.drawboard;

import android.graphics.Path;

public class DrawingItem {

    public DrawingTool tool;

    public Path path;

    public int color;

    public float strokeWidth;

    public float startX;
    public float startY;

    public float endX;
    public float endY;

    public String text = "";

    public DrawingItem(DrawingTool tool,
                       int color,
                       float strokeWidth) {

        this.tool = tool;
        this.color = color;
        this.strokeWidth = strokeWidth;

        this.path = new Path();
    }
}