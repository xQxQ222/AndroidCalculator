package com.example.calculatorlr1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "graph_data.db";

    public static final String TABLE_NAME = "points";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_X = "x_point";
    public static final String COLUMN_Y = "y_point";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_X + " REAL, " +
                    COLUMN_Y + " REAL);";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void clearTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
    }

    public void insertPoint(double x, double y) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_X, x);
        values.put(COLUMN_Y, y);
        db.insert(TABLE_NAME, null, values);
    }

    public List<Point> getExtrema() {
        List<Point> extrema = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COLUMN_X + ", " + COLUMN_Y + " FROM " + TABLE_NAME + " ORDER BY " + COLUMN_X;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.getCount() < 3) {
            cursor.close();
            return extrema;
        }

        List<Point> allPoints = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                allPoints.add(new Point((float) cursor.getDouble(0), (float) cursor.getDouble(1)));
            } while (cursor.moveToNext());
        }
        cursor.close();

        for (int i = 1; i < allPoints.size() - 1; i++) {
            Point prev = allPoints.get(i - 1);
            Point curr = allPoints.get(i);
            Point next = allPoints.get(i + 1);

            if (curr.y > prev.y && curr.y > next.y) {
                extrema.add(curr);
            } else if (curr.y < prev.y && curr.y < next.y) {
                extrema.add(curr);
            }
        }

        return extrema;
    }
}
