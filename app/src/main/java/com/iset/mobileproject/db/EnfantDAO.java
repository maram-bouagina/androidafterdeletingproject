package com.iset.mobileproject.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.iset.mobileproject.models.Enfant;

import java.util.ArrayList;
import java.util.List;

public class EnfantDAO {
    private DatabaseHelper dbHelper;

    public EnfantDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long insertEnfant(Enfant e) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        // id is autoincrement, do not set it to insert
        values.put(DatabaseHelper.COLUMN_ENFANT_NOM, e.getNom());
        values.put(DatabaseHelper.COLUMN_ENFANT_PRENOM, e.getPrenom());
        values.put(DatabaseHelper.COLUMN_ENFANT_AGE, e.getAge());
        values.put(DatabaseHelper.COLUMN_ENFANT_POID, e.getPoid());
        values.put(DatabaseHelper.COLUMN_ENFANT_TAILLE, e.getTaille());
        values.put(DatabaseHelper.COLUMN_ENFANT_LONGUEUR, e.getLongueur());
        long newId = db.insert(DatabaseHelper.TABLE_ENFANT, null, values);
        db.close();
        e.setId(newId);
        return newId;
    }

    public List<Enfant> getAllEnfants() {
        List<Enfant> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_ENFANT, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_ID));
                String nom = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_NOM));
                String prenom = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_PRENOM));
                float age = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_AGE));
                float poid = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_POID));
                float taille = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_TAILLE));
                float longueur = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_LONGUEUR));
                Enfant e = new Enfant(id, nom, prenom, age, poid, taille, longueur);
                list.add(e);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Enfant getEnfantById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_ENFANT_ID + "=?";
        Cursor cursor = db.query(DatabaseHelper.TABLE_ENFANT, null, selection, new String[]{String.valueOf(id)}, null, null, null);
        if (cursor.moveToFirst()) {
            String nom = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_NOM));
            String prenom = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_PRENOM));
            float age = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_AGE));
            float poid = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_POID));
            float taille = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_TAILLE));
            float longueur = cursor.getFloat(cursor.getColumnIndex(DatabaseHelper.COLUMN_ENFANT_LONGUEUR));
            Enfant e = new Enfant(id, nom, prenom, age, poid, taille, longueur);
            cursor.close();
            db.close();
            return e;
        }
        cursor.close();
        db.close();
        return null;
    }
    public int updateEnfant(Enfant e) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ENFANT_NOM, e.getNom());
        values.put(DatabaseHelper.COLUMN_ENFANT_PRENOM, e.getPrenom());
        values.put(DatabaseHelper.COLUMN_ENFANT_AGE, e.getAge());
        values.put(DatabaseHelper.COLUMN_ENFANT_POID, e.getPoid());
        values.put(DatabaseHelper.COLUMN_ENFANT_TAILLE, e.getTaille());
        values.put(DatabaseHelper.COLUMN_ENFANT_LONGUEUR, e.getLongueur());
        int rows = db.update(DatabaseHelper.TABLE_ENFANT, values, DatabaseHelper.COLUMN_ENFANT_ID + "=?", new String[]{String.valueOf(e.getId())});
        db.close();
        return rows;
    }

    public int deleteEnfant(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deleted = db.delete(DatabaseHelper.TABLE_ENFANT, DatabaseHelper.COLUMN_ENFANT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return deleted;
    }
}
