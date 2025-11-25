package com.iset.mobileproject.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.iset.mobileproject.models.Vaccin;

import java.util.ArrayList;
import java.util.List;

public class VaccinDAO {
    private DatabaseHelper dbHelper;

    public VaccinDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long insertVaccin(Vaccin v, long enfantId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_VACCIN_ENFANT_ID, String.valueOf(enfantId));
        values.put(DatabaseHelper.COLUMN_VACCIN_NOM, v.getNom_v());
        values.put(DatabaseHelper.COLUMN_VACCIN_ETAT, v.getEtat());
        values.put(DatabaseHelper.COLUMN_VACCIN_NB_MUST, v.getNbFoisMustHave());
        values.put(DatabaseHelper.COLUMN_VACCIN_NB_DONE, v.getNbFoisVacciné());
            long newId = db.insert(DatabaseHelper.TABLE_VACCIN, null, values);
            db.close();
            v.setId(newId);
                return newId;
    }

    public List<Vaccin> getVaccinsByEnfantId(long enfantId) {
        List<Vaccin> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
            String selection = DatabaseHelper.COLUMN_VACCIN_ENFANT_ID + "=?";
            Cursor cursor = db.query(DatabaseHelper.TABLE_VACCIN, null, selection, new String[]{String.valueOf(enfantId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Vaccin v = new Vaccin();
                v.setId(cursor.getLong(cursor.getColumnIndex(DatabaseHelper.COLUMN_VACCIN_ID)));
                v.setNom_v(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_VACCIN_NOM)));
                v.setEtat(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_VACCIN_ETAT)));
                v.setNbFoisMustHave(cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_VACCIN_NB_MUST)));
                v.setNbFoisVacciné(cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_VACCIN_NB_DONE)));
                v.setDate(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_VACCIN_DATE)));
                list.add(v);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int updateVaccin(Vaccin v) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_VACCIN_NOM, v.getNom_v());
        values.put(DatabaseHelper.COLUMN_VACCIN_ETAT, v.getEtat());
        values.put(DatabaseHelper.COLUMN_VACCIN_NB_MUST, v.getNbFoisMustHave());
        values.put(DatabaseHelper.COLUMN_VACCIN_NB_DONE, v.getNbFoisVacciné());
        values.put(DatabaseHelper.COLUMN_VACCIN_DATE, v.getDate());
        int rows = db.update(DatabaseHelper.TABLE_VACCIN, values, DatabaseHelper.COLUMN_VACCIN_ID + "=?", new String[]{String.valueOf(v.getId())});
        db.close();
        return rows;
    }
    public int deleteVaccin(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deleted = db.delete(DatabaseHelper.TABLE_VACCIN, DatabaseHelper.COLUMN_VACCIN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return deleted;
    }
    public int deleteVaccinsByEnfantId(long enfantId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deleted = db.delete(DatabaseHelper.TABLE_VACCIN, DatabaseHelper.COLUMN_VACCIN_ENFANT_ID + "=?", new String[]{String.valueOf(enfantId)});
        db.close();
        return deleted;
    }
}
