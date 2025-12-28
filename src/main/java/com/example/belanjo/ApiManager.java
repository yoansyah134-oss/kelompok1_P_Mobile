package com.example.belanjo;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiManager {
    private static final String TAG = "ApiManager";

    // URL Ngrok Anda
    private static final String BASE_URL = "https://findable-christie-encinal.ngrok-free.dev/provider_uas_api/";

    private static final String REGISTER_URL = BASE_URL + "register.php";
    private static final String LOGIN_URL = BASE_URL + "login.php";
    private static final String GET_SALDO_URL = BASE_URL + "get_saldo.php";
    private static final String ISI_PULSA_URL = BASE_URL + "isi_pulsa.php";
    private static final String GET_HISTORY_URL = BASE_URL + "get_history.php";

    private final ExecutorService executor;
    private final Handler mainHandler;

    private static ApiManager instance;

    public static synchronized ApiManager getInstance() {
        if (instance == null) {
            instance = new ApiManager();
        }
        return instance;
    }

    private ApiManager() {
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    // Interface untuk callback
    public interface ApiCallback {
        void onSuccess(JSONObject response);
        void onError(String error);
    }

    // Method untuk register
    public void register(String nama, String email, String nomorTelepon, String password, ApiCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(REGISTER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                // Kirim data
                String postData = "nama=" + URLEncoder.encode(nama, "UTF-8") +
                        "&email=" + URLEncoder.encode(email, "UTF-8") +
                        "&nomor_telepon=" + URLEncoder.encode(nomorTelepon, "UTF-8") +
                        "&password=" + URLEncoder.encode(password, "UTF-8");

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                // Baca response
                int responseCode = conn.getResponseCode();
                BufferedReader reader;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Log.d(TAG, "Register response: " + response.toString());

                JSONObject jsonResponse = new JSONObject(response.toString());

                // Callback ke UI thread
                mainHandler.post(() -> {
                    if (jsonResponse.optBoolean("success", false)) {
                        callback.onSuccess(jsonResponse);
                    } else {
                        callback.onError(jsonResponse.optString("message", "Registrasi gagal"));
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Register error", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }

    // Method untuk login
    public void login(String nomorTelepon, String password, ApiCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(LOGIN_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                // Kirim data
                String postData = "nomor_telepon=" + URLEncoder.encode(nomorTelepon, "UTF-8") +
                        "&password=" + URLEncoder.encode(password, "UTF-8");

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                // Baca response
                int responseCode = conn.getResponseCode();
                BufferedReader reader;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Log.d(TAG, "Login response: " + response.toString());

                // Cek apakah response adalah JSON yang valid
                String responseStr = response.toString().trim();
                if (responseStr.startsWith("<!DOCTYPE") || responseStr.startsWith("<html")) {
                    mainHandler.post(() -> callback.onError("Server mengembalikan HTML, bukan JSON. Cek URL API Anda!"));
                    return;
                }

                JSONObject jsonResponse = new JSONObject(responseStr);

                // Callback ke UI thread
                mainHandler.post(() -> {
                    if (jsonResponse.optBoolean("success", false)) {
                        callback.onSuccess(jsonResponse);
                    } else {
                        callback.onError(jsonResponse.optString("message", "Login gagal"));
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Login error", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }

    // Method untuk get saldo
    public void getSaldo(String nomorTelepon, ApiCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(GET_SALDO_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String postData = "nomor_telepon=" + URLEncoder.encode(nomorTelepon, "UTF-8");

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Log.d(TAG, "Get saldo response: " + response.toString());
                JSONObject jsonResponse = new JSONObject(response.toString());

                mainHandler.post(() -> {
                    if (jsonResponse.optBoolean("success", false)) {
                        callback.onSuccess(jsonResponse);
                    } else {
                        callback.onError(jsonResponse.optString("message", "Gagal ambil saldo"));
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Get saldo error", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }

    // Method untuk isi pulsa
    public void isiPulsa(String nomorTelepon, String nomorTujuan, int nominal, ApiCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(ISI_PULSA_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String postData = "nomor_telepon=" + URLEncoder.encode(nomorTelepon, "UTF-8") +
                        "&nomor_tujuan=" + URLEncoder.encode(nomorTujuan, "UTF-8") +
                        "&nominal=" + nominal;

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Log.d(TAG, "Isi pulsa response: " + response.toString());
                JSONObject jsonResponse = new JSONObject(response.toString());

                mainHandler.post(() -> {
                    if (jsonResponse.optBoolean("success", false)) {
                        callback.onSuccess(jsonResponse);
                    } else {
                        callback.onError(jsonResponse.optString("message", "Isi pulsa gagal"));
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Isi pulsa error", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }

    // Method untuk get history transaksi
    public void getHistory(String nomorTelepon, ApiCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(GET_HISTORY_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String postData = "nomor_telepon=" + URLEncoder.encode(nomorTelepon, "UTF-8") +
                        "&limit=50";

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Log.d(TAG, "Get history response: " + response.toString());
                JSONObject jsonResponse = new JSONObject(response.toString());

                mainHandler.post(() -> {
                    if (jsonResponse.optBoolean("success", false)) {
                        callback.onSuccess(jsonResponse);
                    } else {
                        callback.onError(jsonResponse.optString("message", "Gagal ambil history"));
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Get history error", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }
}