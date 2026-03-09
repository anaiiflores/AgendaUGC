package com.example.agendaugc.data.model.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.agendaugc.data.model.User;

public class UsersOpenHelper extends SQLiteOpenHelper {

    private static final String TAG = UsersOpenHelper.class.getSimpleName();

    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "agenda_ugc.db";

    public static final String USERS_TABLE = "users";
    public static final String KEY_ID = "_id";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_PASS = "password";

    // IMPORTANTE: IF NOT EXISTS
    private static final String USERS_TABLE_CREATE =
            "CREATE TABLE IF NOT EXISTS " + USERS_TABLE + " (" +
                    KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    KEY_EMAIL + " TEXT NOT NULL UNIQUE, " +
                    KEY_PASS + " TEXT NOT NULL" +
                    ");";

    private SQLiteDatabase mWritableDB;
    private SQLiteDatabase mReadableDB;

    public UsersOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

        //garantiza la tabla aunque la BD ya exista
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.execSQL(USERS_TABLE_CREATE);
            Log.d(TAG, "ensureUsersTable OK");
        } catch (Exception e) {
            Log.e(TAG, "ensureUsersTable EXCEPTION: " + e.getMessage());
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate() -> creating users table");
        db.execSQL(USERS_TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading DB from " + oldVersion + " to " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS " + USERS_TABLE);
        onCreate(db);
    }

    public long insert(User u) {
        long newId = -1;
        try {
            if (mWritableDB == null) mWritableDB = getWritableDatabase();

            ContentValues v = new ContentValues();
            v.put(KEY_EMAIL, u.email);
            v.put(KEY_PASS, u.password);

            newId = mWritableDB.insert(USERS_TABLE, null, v);
            Log.d(TAG, "INSERT user -> email=" + u.email + " id=" + newId);

        } catch (Exception e) {
            Log.e(TAG, "INSERT EXCEPTION: " + e.getMessage());
        }
        return newId;
    }

    public boolean login(String email, String pass) {
        Cursor cursor = null;

        try {
            if (mReadableDB == null) mReadableDB = getReadableDatabase();

            cursor = mReadableDB.query(
                    USERS_TABLE,
                    new String[]{KEY_ID},
                    KEY_EMAIL + " = ? AND " + KEY_PASS + " = ?",
                    new String[]{email, pass},
                    null, null, null
            );

            boolean ok = cursor != null && cursor.moveToFirst();
            Log.d(TAG, "LOGIN -> email=" + email + " result=" + ok);
            return ok;

        } catch (Exception e) {
            Log.e(TAG, "LOGIN EXCEPTION: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // Para detectar “email ya existe” (y no quedarte bloqueada)
    public boolean existsEmail(String email) {
        Cursor cursor = null;
        try {
            if (mReadableDB == null) mReadableDB = getReadableDatabase();

            cursor = mReadableDB.query(
                    USERS_TABLE,
                    new String[]{KEY_ID},
                    KEY_EMAIL + " = ?",
                    new String[]{email},
                    null, null, null
            );
            boolean exists = cursor != null && cursor.moveToFirst();
            Log.d(TAG, "EXISTS email=" + email + " -> " + exists);
            return exists;

        } catch (Exception e) {
            Log.e(TAG, "EXISTS EXCEPTION: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public long count() {
        try {
            if (mReadableDB == null) mReadableDB = getReadableDatabase();
            long c = DatabaseUtils.queryNumEntries(mReadableDB, USERS_TABLE);
            Log.d(TAG, "COUNT users=" + c);
            return c;
        } catch (Exception e) {
            Log.e(TAG, "COUNT EXCEPTION: " + e.getMessage());
            return 0;
        }
    }

    public void deleteAll() {
        try {
            if (mWritableDB == null) mWritableDB = getWritableDatabase();
            int rows = mWritableDB.delete(USERS_TABLE, null, null);
            Log.d(TAG, "DELETE ALL USERS -> rows=" + rows);
        } catch (Exception e) {
            Log.e(TAG, "DELETE ALL USERS EXCEPTION: " + e.getMessage());
        }
    }
}