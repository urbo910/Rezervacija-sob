package com.example.rezervacijahotela;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Pomožni razred za upravljanje z SQLite bazo podatkov.
 * Omogoča ustvarjanje tabel in izvajanje vseh operacij nad podatki (vstavljanje, branje, posodabljanje, brisanje).
 */
public class HotelDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hotel.db";
    private static final int DATABASE_VERSION = 2;

    // Konstante za tabelo sob
    public static final String TABLE_ROOMS = "rooms";
    public static final String COLUMN_ROOM_ID = "id";
    public static final String COLUMN_ROOM_NUMBER = "roomNumber";
    public static final String COLUMN_ROOM_TYPE = "roomType";
    public static final String COLUMN_ROOM_PRICE = "price";
    public static final String COLUMN_ROOM_STATUS = "status";

    // Konstante za tabelo rezervacij
    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String COLUMN_RES_ID = "id";
    public static final String COLUMN_RES_GUEST_NAME = "guestName";
    public static final String COLUMN_RES_ROOM_ID = "roomId";
    public static final String COLUMN_RES_CHECK_IN = "checkInDate";
    public static final String COLUMN_RES_CHECK_OUT = "checkOutDate";
    public static final String COLUMN_RES_STATUS = "reservationStatus";

    // Konstante za tabelo uporabnikov
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_ROLE = "role";

    public HotelDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Ustvarjanje tabel ob prvem zagonu
        String createRoomsTable = "CREATE TABLE " + TABLE_ROOMS + " (" +
                COLUMN_ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ROOM_NUMBER + " TEXT UNIQUE, " +
                COLUMN_ROOM_TYPE + " TEXT, " +
                COLUMN_ROOM_PRICE + " REAL, " +
                COLUMN_ROOM_STATUS + " TEXT)";

        String createReservationsTable = "CREATE TABLE " + TABLE_RESERVATIONS + " (" +
                COLUMN_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RES_GUEST_NAME + " TEXT, " +
                COLUMN_RES_ROOM_ID + " INTEGER, " +
                COLUMN_RES_CHECK_IN + " TEXT, " +
                COLUMN_RES_CHECK_OUT + " TEXT, " +
                COLUMN_RES_STATUS + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_RES_ROOM_ID + ") REFERENCES " + TABLE_ROOMS + "(" + COLUMN_ROOM_ID + "))";

        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT UNIQUE, " +
                COLUMN_USER_PASSWORD + " TEXT, " +
                COLUMN_USER_ROLE + " TEXT)";

        db.execSQL(createRoomsTable);
        db.execSQL(createReservationsTable);
        db.execSQL(createUsersTable);

        // Vstavljanje privzetih uporabnikov
        insertDefaultUser(db, "admin", "admin123", "admin");
        insertDefaultUser(db, "user", "user123", "user");

        // Vstavljanje začetnih testnih sob
        for (int i = 1; i <= 10; i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_ROOM_NUMBER, "Room " + (100 + i));
            values.put(COLUMN_ROOM_TYPE, i % 2 == 0 ? "Deluxe" : "Standard");
            values.put(COLUMN_ROOM_PRICE, 50.0 + (i * 10));
            values.put(COLUMN_ROOM_STATUS, "Available");
            db.insert(TABLE_ROOMS, null, values);
        }
    }

    private void insertDefaultUser(SQLiteDatabase db, String user, String pass, String role) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user);
        values.put(COLUMN_USER_PASSWORD, pass);
        values.put(COLUMN_USER_ROLE, role);
        db.insert(TABLE_USERS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Posodobitev baze (brisanje starih tabel in ponovno ustvarjanje)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Preveri prijavo uporabnika.
     * @return Vloga uporabnika ("admin" ali "user") ali null, če prijava ni uspešna.
     */
    public String checkUserRole(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String role = null;
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ROLE}, 
                COLUMN_USER_NAME + "=? AND " + COLUMN_USER_PASSWORD + "=?", 
                new String[]{username, password}, null, null, null);
        
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    /**
     * Preveri, ali uporabnik obstaja.
     */
    public boolean userExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_NAME + "=?", new String[]{username}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    /**
     * Registrira novega uporabnika.
     */
    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, username);
        values.put(COLUMN_USER_PASSWORD, password);
        values.put(COLUMN_USER_ROLE, "user");
        return db.insert(TABLE_USERS, null, values);
    }

    /**
     * Doda novo sobo.
     */
    public long insertRoom(String number, String type, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_NUMBER, number);
        values.put(COLUMN_ROOM_TYPE, type);
        values.put(COLUMN_ROOM_PRICE, price);
        values.put(COLUMN_ROOM_STATUS, "Available");
        return db.insert(TABLE_ROOMS, null, values);
    }

    /**
     * Posodobi podatke o sobi.
     */
    public int updateRoom(int id, String number, String type, double price, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_NUMBER, number);
        values.put(COLUMN_ROOM_TYPE, type);
        values.put(COLUMN_ROOM_PRICE, price);
        values.put(COLUMN_ROOM_STATUS, status);
        return db.update(TABLE_ROOMS, values, COLUMN_ROOM_ID + "=?", new String[]{String.valueOf(id)});
    }

    /**
     * Izbriše sobo.
     */
    public int deleteRoom(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_ROOMS, COLUMN_ROOM_ID + "=?", new String[]{String.valueOf(id)});
    }

    /**
     * Pridobi vse sobe z neobveznim sortiranjem in filtriranjem.
     */
    public List<Room> getAllRooms(String sortBy, String filterStatus) {
        List<Room> rooms = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = null;
        String[] selectionArgs = null;
        
        if (filterStatus != null && !filterStatus.isEmpty()) {
            selection = COLUMN_ROOM_STATUS + "=?";
            selectionArgs = new String[]{filterStatus};
        }

        Cursor cursor = db.query(TABLE_ROOMS, null, selection, selectionArgs, null, null, sortBy);
        if (cursor.moveToFirst()) {
            do {
                rooms.add(new Room(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ROOM_PRICE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return rooms;
    }

    /**
     * Išče sobe po številki ali tipu.
     */
    public List<Room> searchRooms(String query) {
        List<Room> rooms = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_ROOM_NUMBER + " LIKE ? OR " + COLUMN_ROOM_TYPE + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%", "%" + query + "%"};
        Cursor cursor = db.query(TABLE_ROOMS, null, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                rooms.add(new Room(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ROOM_PRICE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return rooms;
    }

    /**
     * Preveri razpoložljivost sobe za določeno obdobje.
     */
    public boolean isRoomAvailable(int roomId, String checkIn, String checkOut) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_RESERVATIONS + " WHERE " +
                COLUMN_RES_ROOM_ID + " = ? AND " +
                COLUMN_RES_STATUS + " = 'Active' AND NOT (" +
                "checkOutDate <= ? OR checkInDate >= ?)";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(roomId), checkIn, checkOut});
        boolean available = true;
        if (cursor.moveToFirst()) {
            available = cursor.getInt(0) == 0;
        }
        cursor.close();
        return available;
    }

    /**
     * Ustvari novo rezervacijo.
     */
    public long reserveRoom(String guestName, int roomId, String checkIn, String checkOut) {
        if (!isRoomAvailable(roomId, checkIn, checkOut)) {
            return -1;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues resValues = new ContentValues();
        resValues.put(COLUMN_RES_GUEST_NAME, guestName);
        resValues.put(COLUMN_RES_ROOM_ID, roomId);
        resValues.put(COLUMN_RES_CHECK_IN, checkIn);
        resValues.put(COLUMN_RES_CHECK_OUT, checkOut);
        resValues.put(COLUMN_RES_STATUS, "Active");
        
        return db.insert(TABLE_RESERVATIONS, null, resValues);
    }

    /**
     * Posodobi status sobe.
     */
    public void updateRoomStatus(int roomId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_STATUS, status);
        db.update(TABLE_ROOMS, values, COLUMN_ROOM_ID + "=?", new String[]{String.valueOf(roomId)});
    }

    /**
     * Pridobi vse rezervacije (vključno s številkami sob).
     */
    public List<Reservation> getReservations() {
        List<Reservation> reservations = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, rm." + COLUMN_ROOM_NUMBER + " FROM " + TABLE_RESERVATIONS + " r " +
                "JOIN " + TABLE_ROOMS + " rm ON r." + COLUMN_RES_ROOM_ID + " = rm." + COLUMN_ROOM_ID;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                reservations.add(new Reservation(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_GUEST_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_CHECK_IN)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_CHECK_OUT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return reservations;
    }

    /**
     * Prekliče rezervacijo.
     */
    public void cancelReservation(int resId, int roomId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_RESERVATIONS, COLUMN_RES_ID + "=?", new String[]{String.valueOf(resId)});
            updateRoomStatus(roomId, "Available");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Pridobi časovna obdobja, ko je soba že rezervirana.
     * Uporabno za prikaz zasedenosti v koledarju.
     */
    public List<long[]> getReservedRanges(int roomId) {
        List<long[]> ranges = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RESERVATIONS, new String[]{COLUMN_RES_CHECK_IN, COLUMN_RES_CHECK_OUT},
                COLUMN_RES_ROOM_ID + "=? AND " + COLUMN_RES_STATUS + "='Active'",
                new String[]{String.valueOf(roomId)}, null, null, null);

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));

        if (cursor.moveToFirst()) {
            do {
                try {
                    long start = sdf.parse(cursor.getString(0)).getTime();
                    long end = sdf.parse(cursor.getString(1)).getTime();
                    ranges.add(new long[]{start, end});
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return ranges;
    }
}
