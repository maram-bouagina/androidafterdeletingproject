package com.iset.mobileproject.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "kidhealth.db";
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_ENFANT = "enfant";
    public static final String COLUMN_ENFANT_ID = "id"; // INTEGER PRIMARY KEY AUTOINCREMENT
    public static final String COLUMN_ENFANT_NOM = "nom";
    public static final String COLUMN_ENFANT_PRENOM = "prenom";
    public static final String COLUMN_ENFANT_AGE = "age";
    public static final String COLUMN_ENFANT_POID = "poid";
    public static final String COLUMN_ENFANT_TAILLE = "taille";
    public static final String COLUMN_ENFANT_LONGUEUR = "longueur";

    public static final String TABLE_VACCIN = "vaccin";
    public static final String COLUMN_VACCIN_ID = "id";
    public static final String COLUMN_VACCIN_ENFANT_ID = "enfant_id";
    public static final String COLUMN_VACCIN_NOM = "nom";
    public static final String COLUMN_VACCIN_ETAT = "etat";
    public static final String COLUMN_VACCIN_NB_MUST = "nb_must";
    public static final String COLUMN_VACCIN_NB_DONE = "nb_done";
    public static final String COLUMN_VACCIN_DATE = "date";

        private static final String CREATE_TABLE_ENFANT =
            "CREATE TABLE " + TABLE_ENFANT + " ("
                + COLUMN_ENFANT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_ENFANT_NOM + " TEXT, "
                + COLUMN_ENFANT_PRENOM + " TEXT, "
                + COLUMN_ENFANT_AGE + " REAL, "
                + COLUMN_ENFANT_POID + " REAL, "
                + COLUMN_ENFANT_TAILLE + " REAL, "
                + COLUMN_ENFANT_LONGUEUR + " REAL"
                + ");";

        private static final String CREATE_TABLE_VACCIN =
            "CREATE TABLE " + TABLE_VACCIN + " ("
                + COLUMN_VACCIN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_VACCIN_ENFANT_ID + " INTEGER, "
                + COLUMN_VACCIN_NOM + " TEXT, "
                + COLUMN_VACCIN_ETAT + " TEXT, "
                + COLUMN_VACCIN_NB_MUST + " INTEGER, "
                + COLUMN_VACCIN_NB_DONE + " INTEGER, "
                + COLUMN_VACCIN_DATE + " TEXT"
                + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_ENFANT);
        db.execSQL(CREATE_TABLE_VACCIN);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For this simple project, drop and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VACCIN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENFANT);
        onCreate(db);
    }
}
