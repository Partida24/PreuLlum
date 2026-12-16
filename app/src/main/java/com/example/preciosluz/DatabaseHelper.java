package com.example.preciosluz;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PreciosLuz.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "precios";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fecha TEXT, " +
                "hora TEXT, " +
                "precio REAL)";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void guardarPrecios(ArrayList<PrecioLuz> precios) {

        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_NAME, null, null);

        for (PrecioLuz p : precios) {

            ContentValues values = new ContentValues();

            values.put("fecha", p.getFecha());
            values.put("hora", p.getHora());
            values.put("precio", p.getPrecio());

            db.insert(TABLE_NAME, null, values);
        }

        db.close();
    }

    public ArrayList<PrecioLuz> obtenerPrecios(String fecha) {

        ArrayList<PrecioLuz> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT fecha, hora, precio FROM " + TABLE_NAME +
                        " WHERE fecha = ? ORDER BY hora",
                new String[]{fecha}
        );

        if (cursor.moveToFirst()) {
            do {
                String f = cursor.getString(0);
                String h = cursor.getString(1);
                double p = cursor.getDouble(2);

                lista.add(new PrecioLuz(f, h, p));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return lista;
    }
}
