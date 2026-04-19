package com.example.calculatorlr1;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public class GraphView extends View {
    private static final float X_MIN = -10f;
    private static final float X_MAX = 10f;

    private Paint axisPaint;
    private Paint gridPaint;
    private Paint graphPaint;
    private Paint textPaint;
    private Paint extremaPaint;
    private Path graphPath;

    private DoubleUnaryOperator currentFormula = null;
    private List<Point> extremaPoints = new ArrayList<>();

    public GraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initComponents();
    }

    private void initComponents() {
        gridPaint = new Paint();
        gridPaint.setColor(Color.LTGRAY);
        gridPaint.setStrokeWidth(1f);

        axisPaint = new Paint();
        axisPaint.setColor(Color.BLACK);
        axisPaint.setStrokeWidth(3f);
        axisPaint.setStyle(Paint.Style.STROKE);

        graphPaint = new Paint();
        graphPaint.setColor(Color.BLUE);
        graphPaint.setStrokeWidth(5f);
        graphPaint.setStyle(Paint.Style.STROKE);
        graphPaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(30f);
        textPaint.setAntiAlias(true);

        extremaPaint = new Paint();
        extremaPaint.setColor(Color.RED);
        extremaPaint.setStyle(Paint.Style.FILL);
        extremaPaint.setAntiAlias(true);

        graphPath = new Path();
    }

    public void setData(DoubleUnaryOperator formula, List<Point> extrema) {
        this.currentFormula = formula;
        this.extremaPoints = (extrema != null) ? extrema : new ArrayList<>();
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        float centerX = width / 2f;
        float centerY = height / 2f;

        for (float x = centerX % 30; x < width; x += 30) {
            canvas.drawLine(x, 0, x, height, gridPaint);
        }
        for (float y = centerY % 30; y < height; y += 30) {
            canvas.drawLine(0, y, width, y, gridPaint);
        }

        canvas.drawLine(0, centerY, width, centerY, axisPaint);
        canvas.drawLine(centerX, 0, centerX, height, axisPaint);
        canvas.drawText("X", width - 30, centerY - 10, textPaint);
        canvas.drawText("Y", centerX + 10, 30, textPaint);

        if (currentFormula == null) return;

        float scaleX = width / (X_MAX - X_MIN);
        float scaleY = height / 4f;

        graphPath.reset();
        boolean first = true;
        for (float screenX = 0; screenX <= width; screenX += 2) {
            double xVal = X_MIN + (screenX / width) * (X_MAX - X_MIN);
            double yVal = currentFormula.applyAsDouble(xVal);
            float screenY = centerY - (float) (yVal * scaleY);
            if (first) {
                graphPath.moveTo(screenX, screenY);
                first = false;
            } else {
                graphPath.lineTo(screenX, screenY);
            }
        }
        canvas.drawPath(graphPath, graphPaint);

        for (Point p : extremaPoints) {
            float screenX = centerX + (p.x * scaleX);
            float screenY = centerY - (p.y * scaleY);
            canvas.drawCircle(screenX, screenY, 12f, extremaPaint);
        }
    }
}
