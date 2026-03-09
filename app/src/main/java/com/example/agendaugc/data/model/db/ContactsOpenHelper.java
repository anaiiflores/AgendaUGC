package com.example.agendaugc.data.model.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.agendaugc.data.model.Contact;

import java.util.ArrayList;
import java.util.List;


public class ContactsOpenHelper extends SQLiteOpenHelper {

    private static final String TAG = ContactsOpenHelper.class.getSimpleName();

    private static final int DATABASE_VERSION = 1;

    private static final String DATABASE_NAME = "agenda_ugc.db";

    public static final String CONTACTS_TABLE = "contacts";

    public static final String KEY_ID = "_id";     // columans:
    public static final String KEY_NAME = "name";
    public static final String KEY_COMPANY = "company";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_PHONE = "phone";
    private static final String CONTACTS_TABLE_CREATE =
            "CREATE TABLE " + CONTACTS_TABLE + " (" +
                    KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    KEY_NAME + " TEXT NOT NULL, " +
                    KEY_COMPANY + " TEXT, " +
                    KEY_EMAIL + " TEXT, " +
                    KEY_PHONE + " TEXT" +
                    ");";

    //referencias para no pedir db cada vez
    private SQLiteDatabase mWritableDB;
    private SQLiteDatabase mReadableDB;

    public ContactsOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CONTACTS_TABLE_CREATE);
    }

    // Si subes versión
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading database from " + oldVersion + " to " + newVersion + ". Destroying old data.");
        db.execSQL("DROP TABLE IF EXISTS " + CONTACTS_TABLE);
        onCreate(db);
    }

    public long insert(Contact c) {
        long newId = -1;

        try {
            if (mWritableDB == null) mWritableDB = getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(KEY_NAME, c.name);
            values.put(KEY_COMPANY, c.company);
            values.put(KEY_EMAIL, c.email);
            values.put(KEY_PHONE, c.phone);

            newId = mWritableDB.insert(CONTACTS_TABLE, null, values);

        } catch (Exception e) {
            Log.d(TAG, "INSERT EXCEPTION " + e.getMessage());
        }

        return newId;
    }

    // Devuelve todos ordenados A-Z (sin importar mayúsculas)
    public List<Contact> getAll() {
        List<Contact> out = new ArrayList<>();
        Cursor cursor = null;

        try {
            if (mReadableDB == null) mReadableDB = getReadableDatabase();

            cursor = mReadableDB.query(
                    CONTACTS_TABLE,
                    new String[]{KEY_ID, KEY_NAME, KEY_COMPANY, KEY_EMAIL, KEY_PHONE},
                    null, null, null, null,
                    KEY_NAME + " COLLATE NOCASE ASC"
            );

            while (cursor.moveToNext()) {
                Contact c = new Contact();
                c.id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID));
                c.name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME));
                c.company = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COMPANY));
                c.email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL));
                c.phone = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE));
                out.add(c);
            }

        } catch (Exception e) {
            Log.d(TAG, "GETALL EXCEPTION " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return out;
    }

    //Para editar: obtener 1 contacto por id
    public Contact getById(long id) {
        Cursor cursor = null;

        try {
            if (mReadableDB == null) mReadableDB = getReadableDatabase();

            cursor = mReadableDB.query(
                    CONTACTS_TABLE,
                    new String[]{KEY_ID, KEY_NAME, KEY_COMPANY, KEY_EMAIL, KEY_PHONE},
                    KEY_ID + " = ?",
                    new String[]{String.valueOf(id)},
                    null, null, null
            );

            if (cursor.moveToFirst()) {
                Contact c = new Contact();
                c.id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID));
                c.name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME));
                c.company = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COMPANY));
                c.email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL));
                c.phone = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE));
                return c;
            }

        } catch (Exception e) {
            Log.d(TAG, "GETBYID EXCEPTION " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return null;
    }


    public int delete(long id) {
        int deleted = 0;

        try {
            if (mWritableDB == null) mWritableDB = getWritableDatabase();

            deleted = mWritableDB.delete(
                    CONTACTS_TABLE,
                    KEY_ID + " = ?",
                    new String[]{String.valueOf(id)}
            );

        } catch (Exception e) {
            Log.d(TAG, "DELETE EXCEPTION " + e.getMessage());
        }

        return deleted;
    }

    public int update(Contact c) {
        int rowsUpdated = -1;

        try {
            if (mWritableDB == null) mWritableDB = getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(KEY_NAME, c.name);
            values.put(KEY_COMPANY, c.company);
            values.put(KEY_EMAIL, c.email);
            values.put(KEY_PHONE, c.phone);

            rowsUpdated = mWritableDB.update(
                    CONTACTS_TABLE,
                    values,
                    KEY_ID + " = ?",
                    new String[]{String.valueOf(c.id)}
            );

        } catch (Exception e) {
            Log.d(TAG, "UPDATE EXCEPTION " + e.getMessage());
        }

        return rowsUpdated;
    }


}