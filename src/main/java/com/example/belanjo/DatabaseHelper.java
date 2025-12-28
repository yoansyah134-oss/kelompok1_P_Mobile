package com.example.belanjo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "belanjo.db";
    private static final int DATABASE_VERSION = 5; // ✅ UBAH DARI 4 KE 5

    // Tabel User
    private static final String TABLE_USER = "users";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USER_PHONE = "phone";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_CREATED = "created_at";

    // Tabel Saldo
    private static final String TABLE_SALDO = "saldo";
    private static final String COL_SALDO_ID = "id";
    private static final String COL_SALDO_PHONE = "phone";
    private static final String COL_SALDO_AMOUNT = "saldo";
    private static final String COL_SALDO_UPDATE = "last_update";

    // Tabel Transaksi
    private static final String TABLE_TRANSAKSI = "transaksi";
    private static final String COL_TRANS_ID = "trans_id";
    private static final String COL_TRANS_PHONE = "phone";
    private static final String COL_TRANS_TYPE = "type";
    private static final String COL_TRANS_NOMINAL = "nominal";
    private static final String COL_TRANS_TARGET = "target_phone";
    private static final String COL_TRANS_DATE = "trans_date";
    private static final String COL_TRANS_SALDO_BEFORE = "saldo_before";
    private static final String COL_TRANS_SALDO_AFTER = "saldo_after";

    // Tabel Product
    private static final String TABLE_PRODUCT = "products";
    private static final String COL_PROD_ID = "product_id";
    private static final String COL_PROD_NAME = "product_name";
    private static final String COL_PROD_PRICE = "price";
    private static final String COL_PROD_CATEGORY = "category";
    private static final String COL_PROD_STOCK = "stock";
    private static final String COL_PROD_IMAGE = "image_resource"; // ✅ TAMBAHKAN INI

    // Tabel Cart
    private static final String TABLE_CART = "cart";
    private static final String COL_CART_ID = "cart_id";
    private static final String COL_CART_PHONE = "phone";
    private static final String COL_CART_PROD_ID = "product_id";
    private static final String COL_CART_QTY = "qty";
    private static final String COL_CART_ADDED = "added_at";

    // Tabel Order
    private static final String TABLE_ORDER = "orders";
    private static final String COL_ORDER_ID = "order_id";
    private static final String COL_ORDER_PHONE = "phone";
    private static final String COL_ORDER_TOTAL = "total_amount";
    private static final String COL_ORDER_STATUS = "status";
    private static final String COL_ORDER_DATE = "order_date";

    // Tabel Order Detail
    private static final String TABLE_ORDER_DETAIL = "order_details";
    private static final String COL_DETAIL_ID = "detail_id";
    private static final String COL_DETAIL_ORDER_ID = "order_id";
    private static final String COL_DETAIL_PROD_ID = "product_id";
    private static final String COL_DETAIL_PROD_NAME = "product_name";
    private static final String COL_DETAIL_PROD_PRICE = "product_price";
    private static final String COL_DETAIL_QTY = "qty";
    private static final String COL_DETAIL_SUBTOTAL = "subtotal";

    // Tabel Alamat
    private static final String TABLE_ALAMAT = "alamat";
    private static final String COL_ALAMAT_ID = "alamat_id";
    private static final String COL_ALAMAT_PHONE = "phone";
    private static final String COL_ALAMAT_LABEL = "label";
    private static final String COL_ALAMAT_PENERIMA = "penerima";
    private static final String COL_ALAMAT_TELP = "no_telp";
    private static final String COL_ALAMAT_LENGKAP = "alamat_lengkap";
    private static final String COL_ALAMAT_CATATAN = "catatan";
    private static final String COL_ALAMAT_IS_DEFAULT = "is_default";
    private static final String COL_ALAMAT_CREATED = "created_at";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create table users
        String createUserTable = "CREATE TABLE " + TABLE_USER + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_PHONE + " TEXT UNIQUE NOT NULL, " +
                COL_USER_EMAIL + " TEXT NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_CREATED + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createUserTable);

        // Create table saldo
        String createSaldoTable = "CREATE TABLE " + TABLE_SALDO + " (" +
                COL_SALDO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SALDO_PHONE + " TEXT UNIQUE NOT NULL, " +
                COL_SALDO_AMOUNT + " INTEGER DEFAULT 0, " +
                COL_SALDO_UPDATE + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(" + COL_SALDO_PHONE + ") REFERENCES " + TABLE_USER + "(" + COL_USER_PHONE + "))";
        db.execSQL(createSaldoTable);

        // Create table transaksi
        String createTransaksiTable = "CREATE TABLE " + TABLE_TRANSAKSI + " (" +
                COL_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TRANS_PHONE + " TEXT NOT NULL, " +
                COL_TRANS_TYPE + " TEXT NOT NULL, " +
                COL_TRANS_NOMINAL + " INTEGER NOT NULL, " +
                COL_TRANS_TARGET + " TEXT, " +
                COL_TRANS_DATE + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                COL_TRANS_SALDO_BEFORE + " INTEGER, " +
                COL_TRANS_SALDO_AFTER + " INTEGER)";
        db.execSQL(createTransaksiTable);

        // ✅ Create table products DENGAN KOLOM IMAGE_RESOURCE
        String createProductTable = "CREATE TABLE " + TABLE_PRODUCT + " (" +
                COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PROD_NAME + " TEXT NOT NULL, " +
                COL_PROD_PRICE + " INTEGER NOT NULL, " +
                COL_PROD_CATEGORY + " TEXT, " +
                COL_PROD_STOCK + " INTEGER DEFAULT 0, " +
                COL_PROD_IMAGE + " TEXT)"; // ✅ TAMBAHKAN KOLOM INI
        db.execSQL(createProductTable);

        // Create table cart
        String createCartTable = "CREATE TABLE " + TABLE_CART + " (" +
                COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CART_PHONE + " TEXT NOT NULL, " +
                COL_CART_PROD_ID + " INTEGER NOT NULL, " +
                COL_CART_QTY + " INTEGER NOT NULL, " +
                COL_CART_ADDED + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(" + COL_CART_PHONE + ") REFERENCES " + TABLE_USER + "(" + COL_USER_PHONE + "), " +
                "FOREIGN KEY(" + COL_CART_PROD_ID + ") REFERENCES " + TABLE_PRODUCT + "(" + COL_PROD_ID + "))";
        db.execSQL(createCartTable);

        // Create table orders
        String createOrderTable = "CREATE TABLE " + TABLE_ORDER + " (" +
                COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ORDER_PHONE + " TEXT NOT NULL, " +
                COL_ORDER_TOTAL + " INTEGER NOT NULL, " +
                COL_ORDER_STATUS + " TEXT DEFAULT 'pending', " +
                COL_ORDER_DATE + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createOrderTable);

        // Create table order_details
        String createOrderDetailTable = "CREATE TABLE " + TABLE_ORDER_DETAIL + " (" +
                COL_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DETAIL_ORDER_ID + " INTEGER NOT NULL, " +
                COL_DETAIL_PROD_ID + " INTEGER NOT NULL, " +
                COL_DETAIL_PROD_NAME + " TEXT NOT NULL, " +
                COL_DETAIL_PROD_PRICE + " INTEGER NOT NULL, " +
                COL_DETAIL_QTY + " INTEGER NOT NULL, " +
                COL_DETAIL_SUBTOTAL + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_DETAIL_ORDER_ID + ") REFERENCES " + TABLE_ORDER + "(" + COL_ORDER_ID + "))";
        db.execSQL(createOrderDetailTable);

        // Create table alamat
        String createAlamatTable = "CREATE TABLE " + TABLE_ALAMAT + " (" +
                COL_ALAMAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ALAMAT_PHONE + " TEXT NOT NULL, " +
                COL_ALAMAT_LABEL + " TEXT NOT NULL, " +
                COL_ALAMAT_PENERIMA + " TEXT NOT NULL, " +
                COL_ALAMAT_TELP + " TEXT NOT NULL, " +
                COL_ALAMAT_LENGKAP + " TEXT NOT NULL, " +
                COL_ALAMAT_CATATAN + " TEXT, " +
                COL_ALAMAT_IS_DEFAULT + " INTEGER DEFAULT 0, " +
                COL_ALAMAT_CREATED + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(" + COL_ALAMAT_PHONE + ") REFERENCES " + TABLE_USER + "(" + COL_USER_PHONE + "))";
        db.execSQL(createAlamatTable);

        // Insert sample products
        insertSampleProducts(db);

        Log.d(TAG, "Database created successfully");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALAMAT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_DETAIL);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSAKSI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALDO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    // ==================== SAMPLE DATA ====================
    // ✅ UPDATE insertSampleProducts DENGAN IMAGE RESOURCE
    private void insertSampleProducts(SQLiteDatabase db) {
        String[] products = {
                "Nasi Goreng|15000|MAKANAN|100|ic_nasi_goreng",
                "Mie Ayam|12000|MAKANAN|100|ic_mie_ayam",
                "Sate Ayam|20000|MAKANAN|50|ic_sate",
                "Es Teh|5000|MINUMAN|200|ic_es_teh",
                "Kopi|8000|MINUMAN|150|ic_kopi",
                "Jus Jeruk|10000|MINUMAN|100|ic_jus",
                "Serum Wajah|150000|SKINCARE|30|ic_serum",
                "Facial Wash|75000|SKINCARE|50|ic_facial_wash",
                "Moisturizer|120000|SKINCARE|40|ic_moisturizer"
        };

        for (String prod : products) {
            String[] data = prod.split("\\|");
            ContentValues values = new ContentValues();
            values.put(COL_PROD_NAME, data[0]);
            values.put(COL_PROD_PRICE, Integer.parseInt(data[1]));
            values.put(COL_PROD_CATEGORY, data[2]);
            values.put(COL_PROD_STOCK, Integer.parseInt(data[3]));
            values.put(COL_PROD_IMAGE, data[4]); // ✅ TAMBAHKAN INI
            db.insert(TABLE_PRODUCT, null, values);
        }
    }

    // ==================== USER MANAGEMENT ====================
    public boolean registerUser(String phone, String email, String password, String name) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            if (isPhoneExists(phone)) {
                Log.e(TAG, "Phone number already registered");
                return false;
            }

            ContentValues values = new ContentValues();
            values.put(COL_USER_PHONE, phone);
            values.put(COL_USER_EMAIL, email);
            values.put(COL_USER_PASSWORD, password);
            values.put(COL_USER_NAME, name);

            long result = db.insert(TABLE_USER, null, values);

            if (result != -1) {
                initUserSaldo(phone);
                Log.d(TAG, "User registered: " + phone);
                return true;
            }
            return false;

        } catch (Exception e) {
            Log.e(TAG, "Register error", e);
            return false;
        }
    }

    public boolean loginUser(String phone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USER,
                new String[]{COL_USER_ID},
                COL_USER_PHONE + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{phone, password},
                null, null, null);

        boolean isValid = cursor.getCount() > 0;
        cursor.close();

        Log.d(TAG, "Login attempt for " + phone + ": " + (isValid ? "SUCCESS" : "FAILED"));
        return isValid;
    }

    public boolean isPhoneExists(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USER,
                new String[]{COL_USER_ID},
                COL_USER_PHONE + "=?",
                new String[]{phone},
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public UserInfo getUserInfo(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USER,
                null,
                COL_USER_PHONE + "=?",
                new String[]{phone},
                null, null, null);

        UserInfo userInfo = null;
        if (cursor.moveToFirst()) {
            userInfo = new UserInfo();
            userInfo.phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE));
            userInfo.email = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL));
            userInfo.name = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME));
        }
        cursor.close();
        return userInfo;
    }

    // ==================== SALDO MANAGEMENT ====================
    public int getSaldo(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        int saldo = 0;

        Cursor cursor = db.query(TABLE_SALDO,
                new String[]{COL_SALDO_AMOUNT},
                COL_SALDO_PHONE + "=?",
                new String[]{phone},
                null, null, null);

        if (cursor.moveToFirst()) {
            saldo = cursor.getInt(0);
        }
        cursor.close();

        return saldo;
    }

    public void initUserSaldo(String phone) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.query(TABLE_SALDO,
                new String[]{COL_SALDO_ID},
                COL_SALDO_PHONE + "=?",
                new String[]{phone},
                null, null, null);

        if (!cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put(COL_SALDO_PHONE, phone);
            values.put(COL_SALDO_AMOUNT, 0);
            db.insert(TABLE_SALDO, null, values);
            Log.d(TAG, "Init saldo for user: " + phone);
        }
        cursor.close();
    }

    public boolean topUpSaldo(String phone, int nominal) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        try {
            int saldoBefore = getSaldo(phone);
            int saldoAfter = saldoBefore + nominal;

            ContentValues values = new ContentValues();
            values.put(COL_SALDO_AMOUNT, saldoAfter);
            values.put(COL_SALDO_UPDATE, System.currentTimeMillis());

            int rowsAffected = db.update(TABLE_SALDO, values, COL_SALDO_PHONE + "=?", new String[]{phone});

            if (rowsAffected == 0) {
                values.put(COL_SALDO_PHONE, phone);
                db.insert(TABLE_SALDO, null, values);
            }

            ContentValues transValues = new ContentValues();
            transValues.put(COL_TRANS_PHONE, phone);
            transValues.put(COL_TRANS_TYPE, "topup");
            transValues.put(COL_TRANS_NOMINAL, nominal);
            transValues.put(COL_TRANS_SALDO_BEFORE, saldoBefore);
            transValues.put(COL_TRANS_SALDO_AFTER, saldoAfter);
            db.insert(TABLE_TRANSAKSI, null, transValues);

            db.setTransactionSuccessful();
            Log.d(TAG, "Top up success: " + phone);
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Top up error", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean isiPulsa(String phoneFrom, String phoneTo, int nominal) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        try {
            if (!isPhoneExists(phoneTo)) {
                Log.e(TAG, "Target phone not registered");
                return false;
            }

            int saldoFromBefore = getSaldo(phoneFrom);
            if (saldoFromBefore < nominal) {
                Log.e(TAG, "Saldo tidak cukup");
                return false;
            }

            int saldoFromAfter = saldoFromBefore - nominal;
            int saldoToBefore = getSaldo(phoneTo);
            int saldoToAfter = saldoToBefore + nominal;

            ContentValues senderValues = new ContentValues();
            senderValues.put(COL_SALDO_AMOUNT, saldoFromAfter);
            senderValues.put(COL_SALDO_UPDATE, System.currentTimeMillis());
            db.update(TABLE_SALDO, senderValues, COL_SALDO_PHONE + "=?", new String[]{phoneFrom});

            ContentValues receiverValues = new ContentValues();
            receiverValues.put(COL_SALDO_AMOUNT, saldoToAfter);
            receiverValues.put(COL_SALDO_UPDATE, System.currentTimeMillis());

            int updated = db.update(TABLE_SALDO, receiverValues, COL_SALDO_PHONE + "=?", new String[]{phoneTo});

            if (updated == 0) {
                receiverValues.put(COL_SALDO_PHONE, phoneTo);
                db.insert(TABLE_SALDO, null, receiverValues);
            }

            ContentValues transSender = new ContentValues();
            transSender.put(COL_TRANS_PHONE, phoneFrom);
            transSender.put(COL_TRANS_TYPE, "isi_pulsa");
            transSender.put(COL_TRANS_NOMINAL, nominal);
            transSender.put(COL_TRANS_TARGET, phoneTo);
            transSender.put(COL_TRANS_SALDO_BEFORE, saldoFromBefore);
            transSender.put(COL_TRANS_SALDO_AFTER, saldoFromAfter);
            db.insert(TABLE_TRANSAKSI, null, transSender);

            ContentValues transReceiver = new ContentValues();
            transReceiver.put(COL_TRANS_PHONE, phoneTo);
            transReceiver.put(COL_TRANS_TYPE, "terima_pulsa");
            transReceiver.put(COL_TRANS_NOMINAL, nominal);
            transReceiver.put(COL_TRANS_TARGET, phoneFrom);
            transReceiver.put(COL_TRANS_SALDO_BEFORE, saldoToBefore);
            transReceiver.put(COL_TRANS_SALDO_AFTER, saldoToAfter);
            db.insert(TABLE_TRANSAKSI, null, transReceiver);

            db.setTransactionSuccessful();
            Log.d(TAG, "Transfer sukses: " + phoneFrom + " -> " + phoneTo);
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Isi pulsa error", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public Cursor getRiwayatTransaksi(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_TRANSAKSI,
                null,
                COL_TRANS_PHONE + "=?",
                new String[]{phone},
                null, null,
                COL_TRANS_DATE + " DESC",
                "20");
    }

    // ==================== PRODUCT MANAGEMENT ====================
    public Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PRODUCT, null, null, null, null, null, COL_PROD_NAME + " ASC");
    }

    public Cursor getProductsByCategory(String category) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PRODUCT, null,
                COL_PROD_CATEGORY + "=?",
                new String[]{category},
                null, null, COL_PROD_NAME + " ASC");
    }

    // ==================== CART MANAGEMENT ====================
    public boolean addToCart(String phone, int productId, int qty) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            Cursor cursor = db.query(TABLE_CART,
                    new String[]{COL_CART_ID, COL_CART_QTY},
                    COL_CART_PHONE + "=? AND " + COL_CART_PROD_ID + "=?",
                    new String[]{phone, String.valueOf(productId)},
                    null, null, null);

            if (cursor.moveToFirst()) {
                int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CART_QTY));
                int newQty = currentQty + qty;

                ContentValues values = new ContentValues();
                values.put(COL_CART_QTY, newQty);

                db.update(TABLE_CART, values,
                        COL_CART_PHONE + "=? AND " + COL_CART_PROD_ID + "=?",
                        new String[]{phone, String.valueOf(productId)});
            } else {
                ContentValues values = new ContentValues();
                values.put(COL_CART_PHONE, phone);
                values.put(COL_CART_PROD_ID, productId);
                values.put(COL_CART_QTY, qty);
                db.insert(TABLE_CART, null, values);
            }

            cursor.close();
            Log.d(TAG, "Added to cart: " + productId);
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Add to cart error", e);
            return false;
        }
    }

    public boolean updateCartQty(String phone, int productId, int qty) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            if (qty <= 0) {
                return removeFromCart(phone, productId);
            }

            ContentValues values = new ContentValues();
            values.put(COL_CART_QTY, qty);

            db.update(TABLE_CART, values,
                    COL_CART_PHONE + "=? AND " + COL_CART_PROD_ID + "=?",
                    new String[]{phone, String.valueOf(productId)});

            return true;
        } catch (Exception e) {
            Log.e(TAG, "Update cart error", e);
            return false;
        }
    }

    public boolean removeFromCart(String phone, int productId) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.delete(TABLE_CART,
                    COL_CART_PHONE + "=? AND " + COL_CART_PROD_ID + "=?",
                    new String[]{phone, String.valueOf(productId)});
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Remove from cart error", e);
            return false;
        }
    }

    public Cursor getCart(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT c." + COL_CART_ID + ", " +
                "c." + COL_CART_PROD_ID + " as product_id, " +
                "p." + COL_PROD_NAME + " as product_name, " +
                "p." + COL_PROD_PRICE + " as price, " +
                "c." + COL_CART_QTY + " as qty, " +
                "(p." + COL_PROD_PRICE + " * c." + COL_CART_QTY + ") as subtotal " +
                "FROM " + TABLE_CART + " c " +
                "INNER JOIN " + TABLE_PRODUCT + " p ON c." + COL_CART_PROD_ID + " = p." + COL_PROD_ID + " " +
                "WHERE c." + COL_CART_PHONE + "=?";

        return db.rawQuery(query, new String[]{phone});
    }

    public int getCartTotal(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        int total = 0;

        String query = "SELECT SUM(p." + COL_PROD_PRICE + " * c." + COL_CART_QTY + ") as total " +
                "FROM " + TABLE_CART + " c " +
                "INNER JOIN " + TABLE_PRODUCT + " p ON c." + COL_CART_PROD_ID + " = p." + COL_PROD_ID + " " +
                "WHERE c." + COL_CART_PHONE + "=?";

        Cursor cursor = db.rawQuery(query, new String[]{phone});
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();

        return total;
    }

    public int getCartItemCount(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;

        Cursor cursor = db.query(TABLE_CART,
                new String[]{"COUNT(*) as count"},
                COL_CART_PHONE + "=?",
                new String[]{phone},
                null, null, null);

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        return count;
    }

    // ==================== CHECKOUT & PAYMENT ====================
    public long checkout(String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        try {
            int totalAmount = getCartTotal(phone);

            if (totalAmount <= 0) {
                Log.e(TAG, "Cart is empty");
                return -1;
            }

            int saldo = getSaldo(phone);
            if (saldo < totalAmount) {
                Log.e(TAG, "Saldo tidak cukup");
                return -2;
            }

            ContentValues orderValues = new ContentValues();
            orderValues.put(COL_ORDER_PHONE, phone);
            orderValues.put(COL_ORDER_TOTAL, totalAmount);
            orderValues.put(COL_ORDER_STATUS, "completed");

            long orderId = db.insert(TABLE_ORDER, null, orderValues);

            if (orderId == -1) {
                return -1;
            }

            Cursor cartCursor = getCart(phone);
            while (cartCursor.moveToNext()) {
                ContentValues detailValues = new ContentValues();
                detailValues.put(COL_DETAIL_ORDER_ID, orderId);
                detailValues.put(COL_DETAIL_PROD_ID,
                        cartCursor.getInt(cartCursor.getColumnIndexOrThrow("product_id")));
                detailValues.put(COL_DETAIL_PROD_NAME,
                        cartCursor.getString(cartCursor.getColumnIndexOrThrow("product_name")));
                detailValues.put(COL_DETAIL_PROD_PRICE,
                        cartCursor.getInt(cartCursor.getColumnIndexOrThrow("price")));
                detailValues.put(COL_DETAIL_QTY,
                        cartCursor.getInt(cartCursor.getColumnIndexOrThrow("qty")));
                detailValues.put(COL_DETAIL_SUBTOTAL,
                        cartCursor.getInt(cartCursor.getColumnIndexOrThrow("subtotal")));

                db.insert(TABLE_ORDER_DETAIL, null, detailValues);
            }
            cartCursor.close();

            int saldoBefore = saldo;
            int saldoAfter = saldo - totalAmount;

            ContentValues saldoValues = new ContentValues();
            saldoValues.put(COL_SALDO_AMOUNT, saldoAfter);
            saldoValues.put(COL_SALDO_UPDATE, System.currentTimeMillis());
            db.update(TABLE_SALDO, saldoValues, COL_SALDO_PHONE + "=?", new String[]{phone});

            ContentValues transValues = new ContentValues();
            transValues.put(COL_TRANS_PHONE, phone);
            transValues.put(COL_TRANS_TYPE, "payment");
            transValues.put(COL_TRANS_NOMINAL, totalAmount);
            transValues.put(COL_TRANS_SALDO_BEFORE, saldoBefore);
            transValues.put(COL_TRANS_SALDO_AFTER, saldoAfter);
            db.insert(TABLE_TRANSAKSI, null, transValues);

            db.delete(TABLE_CART, COL_CART_PHONE + "=?", new String[]{phone});

            db.setTransactionSuccessful();
            Log.d(TAG, "Checkout success, Order ID: " + orderId);
            return orderId;

        } catch (Exception e) {
            Log.e(TAG, "Checkout error", e);
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public Cursor getOrderHistory(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ORDER,
                null,
                COL_ORDER_PHONE + "=?",
                new String[]{phone},
                null, null,
                COL_ORDER_DATE + " DESC");
    }

    public Cursor getOrderDetails(long orderId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ORDER_DETAIL,
                null,
                COL_DETAIL_ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)},
                null, null, null);
    }

    // ==================== ALAMAT MANAGEMENT ====================
    public boolean saveAlamat(String phone, String label, String penerima, String noTelp,
                              String alamatLengkap, String catatan, boolean isDefault) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        try {
            if (isDefault) {
                ContentValues resetValues = new ContentValues();
                resetValues.put(COL_ALAMAT_IS_DEFAULT, 0);
                db.update(TABLE_ALAMAT, resetValues,
                        COL_ALAMAT_PHONE + "=?",
                        new String[]{phone});
            }

            ContentValues values = new ContentValues();
            values.put(COL_ALAMAT_PHONE, phone);
            values.put(COL_ALAMAT_LABEL, label);
            values.put(COL_ALAMAT_PENERIMA, penerima);
            values.put(COL_ALAMAT_TELP, noTelp);
            values.put(COL_ALAMAT_LENGKAP, alamatLengkap);
            values.put(COL_ALAMAT_CATATAN, catatan);
            values.put(COL_ALAMAT_IS_DEFAULT, isDefault ? 1 : 0);

            long result = db.insert(TABLE_ALAMAT, null, values);

            db.setTransactionSuccessful();
            Log.d(TAG, "Alamat saved for user: " + phone);
            return result != -1;

        } catch (Exception e) {
            Log.e(TAG, "Save alamat error", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean updateAlamat(int alamatId, String label, String penerima, String noTelp,
                                String alamatLengkap, String catatan, boolean isDefault, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();

        try {
            if (isDefault) {
                ContentValues resetValues = new ContentValues();
                resetValues.put(COL_ALAMAT_IS_DEFAULT, 0);
                db.update(TABLE_ALAMAT, resetValues,
                        COL_ALAMAT_PHONE + "=?",
                        new String[]{phone});
            }

            ContentValues values = new ContentValues();
            values.put(COL_ALAMAT_LABEL, label);
            values.put(COL_ALAMAT_PENERIMA, penerima);
            values.put(COL_ALAMAT_TELP, noTelp);
            values.put(COL_ALAMAT_LENGKAP, alamatLengkap);
            values.put(COL_ALAMAT_CATATAN, catatan);
            values.put(COL_ALAMAT_IS_DEFAULT, isDefault ? 1 : 0);

            int result = db.update(TABLE_ALAMAT, values,
                    COL_ALAMAT_ID + "=?",
                    new String[]{String.valueOf(alamatId)});

            db.setTransactionSuccessful();
            return result > 0;

        } catch (Exception e) {
            Log.e(TAG, "Update alamat error", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean deleteAlamat(int alamatId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int result = db.delete(TABLE_ALAMAT,
                    COL_ALAMAT_ID + "=?",
                    new String[]{String.valueOf(alamatId)});
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "Delete alamat error", e);
            return false;
        }
    }

    public Cursor getAlamatByUser(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ALAMAT,
                null,
                COL_ALAMAT_PHONE + "=?",
                new String[]{phone},
                null, null,
                COL_ALAMAT_IS_DEFAULT + " DESC, " + COL_ALAMAT_CREATED + " DESC");
    }

    public AlamatInfo getAlamatById(int alamatId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_ALAMAT,
                null,
                COL_ALAMAT_ID + "=?",
                new String[]{String.valueOf(alamatId)},
                null, null, null);

        AlamatInfo alamat = null;
        if (cursor.moveToFirst()) {
            alamat = new AlamatInfo();
            alamat.id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ALAMAT_ID));
            alamat.label = cursor.getString(cursor.getColumnIndexOrThrow(COL_ALAMAT_LABEL));
            alamat.penerima = cursor.getString(cursor.getColumnIndexOrThrow(COL_ALAMAT_PENERIMA));
            alamat.noTelp = cursor.getString(cursor.getColumnIndexOrThrow(COL_ALAMAT_TELP));
            alamat.alamatLengkap = cursor.getString(cursor.getColumnIndexOrThrow(COL_ALAMAT_LENGKAP));
            alamat.catatan = cursor.getString(cursor.getColumnIndexOrThrow(COL_ALAMAT_CATATAN));
            alamat.isDefault = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ALAMAT_IS_DEFAULT)) == 1;
        }
        cursor.close();
        return alamat;
    }

    // ==================== INNER CLASSES ====================
    public static class UserInfo {
        public String phone;
        public String email;
        public String name;
    }

    public static class AlamatInfo {
        public int id;
        public String label;
        public String penerima;
        public String noTelp;
        public String alamatLengkap;
        public String catatan;
        public boolean isDefault;
    }
}